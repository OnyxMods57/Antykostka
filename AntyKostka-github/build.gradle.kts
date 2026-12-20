plugins {
    id("dev.kikugie.loom-back-compat")
}

version = "${sc.properties["mod.version"]}+${sc.current.version}"

// Wersje, na ktorych dziala test w prawdziwym kliencie (API testow Fabric istnieje od 1.21.4).
val clientTestVersions = setOf("1.21.4", "1.21.8", "1.21.11", "26.1.2", "26.4.1")
val clientTests = sc.current.version in clientTestVersions
base.archivesName = sc.properties["mod.id"]

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    sc.current.parsed >= "1.18" -> JavaVersion.VERSION_17
    sc.current.parsed >= "1.17" -> JavaVersion.VERSION_16
    else -> JavaVersion.VERSION_1_8
}

repositories {
    mavenCentral()
}

dependencies {
    val fapiVersion = sc.properties["deps.fabric_api"]
    fun fapi(vararg modules: String) {
        for (it in modules) {
            val dep = fabricApi.module(it, fapiVersion)
            modImplementation(dep)
            include(dep)
        }
    }

    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    val keyModule = if (sc.current.parsed >= "26.1") "fabric-key-mapping-api-v1" else "fabric-key-binding-api-v1"
    // Bez tego modulu Minecraft nie widzi tlumaczen ani ikony moda, gdy gracz nie ma pelnego Fabric API
    val resourceModule = if (sc.current.parsed >= "1.21.10") "fabric-resource-loader-v1" else "fabric-resource-loader-v0"
    fapi("fabric-api-base", keyModule, "fabric-lifecycle-events-v1", resourceModule)

    // Test w prawdziwym kliencie gry.
    if (clientTests) {
        modImplementation(fabricApi.module("fabric-client-gametest-api-v1", fapiVersion))
        modLocalRuntime("net.fabricmc.fabric-api:fabric-api:$fapiVersion")
    }

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

if (clientTests) {
    fabricApi {
        configureTests {
            createSourceSet = true
            modId = "antykostka-gametest"
            enableGameTests = false
            enableClientGameTests = true
            eula = true
        }
    }
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
        generateRunConfig = true
        runDirectory = project.file("run")
    }
}

java {
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release = requiredJava.majorVersion.toInt()
        options.encoding = "UTF-8"
    }

    // Testy planera dzialaja na nowej Javie, niezaleznie od wersji gry.
    named<JavaCompile>("compileTestJava") {
        options.release = maxOf(requiredJava.majorVersion.toInt(), 17)
    }

    test {
        useJUnitPlatform()
    }

    processResources {
        // Ten jar to tylko czesc dla jednej wersji Minecrafta. Gracz dostaje jeden wspolny jar (zadanie combinedJar).
        val mcRange = sc.properties["mod.mc_compat"]
        val mcTitle = mcRange.replace(">=", "").replace("<=", "").replace("~", "").trim().replace(Regex("\\s+"), "-")
        val props = mapOf(
            "id" to "${sc.properties["mod.id"]}-mc",
            "parent" to sc.properties["mod.id"],
            "name" to "${sc.properties["mod.name"]} (Minecraft $mcTitle)",
            "version" to "${sc.properties["mod.version"]}+${sc.current.version}",
            "minecraft" to mcRange,
            "java" to requiredJava.majorVersion,
        )
        props.forEach { (k, v) -> inputs.property(k, v) }
        filesMatching("fabric.mod.json") { expand(props) }
    }

    register<Copy>("collectNested") {
        group = "build"
        description = "Kopiuje czesc dla tej wersji Minecrafta do wspolnego jara"
        val mc = sc.current.version
        from(loomx.modJar.flatMap { it.archiveFile }) { rename { "antykostka-mc-$mc.jar" } }
        into(rootProject.layout.buildDirectory.dir("nested"))
    }
}

// Uruchomienie prawdziwego (produkcyjnego) Minecrafta ze wspolnym jarem, tak jak u gracza.
val combinedJarFile = rootProject.layout.projectDirectory.file("wydanie/${sc.properties["mod.id"]}-${sc.properties["mod.version"]}.jar")

// Sam wspolny jar, bez Fabric API. Gre trzeba zamknac recznie.
tasks.register<net.fabricmc.loom.task.prod.ClientProductionRunTask>("prodClient") {
    group = "verification"
    dependsOn(":combinedJar")
    mods.from(combinedJarFile)
    runDir = layout.projectDirectory.dir("run-prod")
}

if (clientTests) {
    // Testy w kliencie gry na wspolnym jarze, z pelnym Fabric API, tak jak u wiekszosci graczy.
    val prodFabricApi = configurations.create("prodFabricApi") { isTransitive = false }
    dependencies {
        val fapiVersion = sc.properties["deps.fabric_api"]
        prodFabricApi("net.fabricmc.fabric-api:fabric-api:$fapiVersion")
        // Pelne Fabric API nie zawiera modulu testow, trzeba go dodac osobno.
        prodFabricApi(fabricApi.module("fabric-client-gametest-api-v1", fapiVersion))
    }

    val gametestJar = tasks.register<Jar>("gametestJar") {
        from(sourceSets.named("gametest").map { it.output })
        archiveClassifier = "gametest-dev"
    }
    val gametestModJar = if (sc.current.parsed < "26.1") {
        tasks.register<net.fabricmc.loom.task.RemapJarTask>("remapGametestJar") {
            inputFile = gametestJar.flatMap { it.archiveFile }
            archiveClassifier = "gametest"
        }.flatMap { it.archiveFile }
    } else {
        gametestJar.flatMap { it.archiveFile }
    }

    tasks.register<net.fabricmc.loom.task.prod.ClientProductionRunTask>("prodGameTest") {
        group = "verification"
        dependsOn(":combinedJar")
        mods.from(combinedJarFile, gametestModJar, prodFabricApi)
        jvmArgs.add("-Dfabric.client.gametest")
        val dir = layout.projectDirectory.dir("run-prod-test")
        runDir = dir
        val eula = dir.file("eula.txt").asFile
        doFirst {
            eula.parentFile.mkdirs()
            eula.writeText("eula=true\n")
        }
    }
}
