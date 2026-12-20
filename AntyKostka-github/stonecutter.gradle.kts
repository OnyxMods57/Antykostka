stonecutter active "1.21.4"

stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }
    }
}

// Jeden wspolny jar dla wszystkich wersji Minecrafta. W srodku leza czesci dla kazdej wersji,
// a Fabric Loader przy starcie gry laduje tylko te, ktora pasuje.
val toml = file("stonecutter.properties.toml").readText()
fun prop(key: String) = Regex("(?m)^" + Regex.escape(key) + "\\s*=\\s*\"([^\"]*)\"").find(toml)!!.groupValues[1]
val modId = prop("mod.id")
val modName = prop("mod.name")
val modVersion = prop("mod.version")
val mcVersions = Regex("(?m)^\\[\"([^\"]+)\"]").findAll(toml).map { it.groupValues[1] }.toList()
val mcRanges = Regex("(?m)^mod\\.mc_compat\\s*=\\s*\"([^\"]+)\"").findAll(toml).map { it.groupValues[1] }.toList()

val outerModJson = tasks.register("outerModJson") {
    val out = layout.buildDirectory.file("outer/fabric.mod.json")
    val json = buildString {
        appendLine("{")
        appendLine("  \"schemaVersion\": 1,")
        appendLine("  \"id\": \"$modId\",")
        appendLine("  \"version\": \"$modVersion\",")
        appendLine("  \"name\": \"$modName\",")
        appendLine("  \"description\": \"antykostka\",")
        appendLine("  \"authors\": [\"ykkxz\"],")
        appendLine("  \"icon\": \"assets/$modId/icon.png\",")
        appendLine("  \"environment\": \"client\",")
        appendLine("  \"depends\": {")
        appendLine("    \"fabricloader\": \">=0.15.0\",")
        appendLine("    \"minecraft\": [" + mcRanges.joinToString(", ") { "\"$it\"" } + "],")
        appendLine("    \"$modId-mc\": \"*\"")
        appendLine("  },")
        appendLine("  \"jars\": [")
        appendLine(mcVersions.joinToString(",\n") { "    {\"file\": \"META-INF/jars/$modId-mc-$it.jar\"}" })
        appendLine("  ]")
        appendLine("}")
    }
    inputs.property("json", json)
    outputs.file(out)
    doLast { out.get().asFile.writeText(json) }
}

tasks.register<Jar>("combinedJar") {
    group = "build"
    description = "Buduje jeden jar dla wszystkich wersji Minecrafta do folderu wydanie/"
    dependsOn(mcVersions.map { ":$it:collectNested" })
    archiveFileName = "$modId-$modVersion.jar"
    destinationDirectory = layout.projectDirectory.dir("wydanie")
    from(outerModJson)
    from("src/main/resources/assets/$modId/icon.png") { into("assets/$modId") }
    from(layout.buildDirectory.dir("nested")) {
        include(mcVersions.map { "$modId-mc-$it.jar" })
        into("META-INF/jars")
    }
}
