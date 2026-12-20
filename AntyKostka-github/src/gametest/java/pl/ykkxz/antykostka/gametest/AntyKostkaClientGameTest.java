package pl.ykkxz.antykostka.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerContext;
//? if >=26.4 {
/*import net.fabricmc.fabric.api.client.gametest.v1.context.TestDedicatedServerConnection;
*///?} else {
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
//?}
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import pl.ykkxz.antykostka.AntyKostkaClient;
import pl.ykkxz.antykostka.AntyKostkaScreen;
import pl.ykkxz.antykostka.ModConfig;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
public class AntyKostkaClientGameTest implements FabricClientGameTest {
    private static final String HEALING = "minecraft:splash_potion[potion_contents={potion:\"minecraft:healing\"}]";
    private static final String SPEED = "minecraft:splash_potion[potion_contents={potion:\"minecraft:swiftness\"}]";
    private static final int OFFHAND = 40;

    /** Pasek zapisywany przez gracza. Bruk w plecaku i tarcza w drugiej rece nie naleza do ukladu. */
    private static final String[] LAYOUT = {
            "hotbar.0 with minecraft:diamond_sword",
            "hotbar.1 with minecraft:ender_pearl 16",
            "hotbar.2 with minecraft:golden_apple 8",
            "hotbar.3 with " + HEALING,
            "hotbar.4 with " + SPEED,
            "hotbar.8 with minecraft:totem_of_undying",
            "inventory.0 with minecraft:cobblestone 64",
            "weapon.offhand with minecraft:shield",
    };

    /** Ten sam ekwipunek po kostce, ktora wymieszala pasek. */
    private static final String[] SHUFFLED = {
            "hotbar.0 with " + SPEED,
            "hotbar.1 with minecraft:totem_of_undying",
            "hotbar.2 with minecraft:ender_pearl 16",
            "hotbar.3 with minecraft:diamond_sword",
            "hotbar.4 with " + HEALING,
            "hotbar.7 with minecraft:golden_apple 8",
            "inventory.0 with minecraft:cobblestone 64",
            "weapon.offhand with minecraft:shield",
    };

    /** Totem lezy w plecaku: AntyKostka nie moze go stamtad ruszyc. */
    private static final String[] TOTEM_IN_BACKPACK = {
            "hotbar.0 with minecraft:ender_pearl 16",
            "hotbar.1 with minecraft:diamond_sword",
            "hotbar.2 with minecraft:golden_apple 8",
            "hotbar.3 with " + SPEED,
            "hotbar.4 with " + HEALING,
            "inventory.5 with minecraft:totem_of_undying",
            "inventory.0 with minecraft:cobblestone 64",
            "weapon.offhand with minecraft:shield",
    };

    private record Expect(String id, int count, Holder<Potion> potion) {
    }

    private static Map<Integer, Expect> layoutExpect() {
        Map<Integer, Expect> map = new HashMap<>();
        map.put(0, new Expect("minecraft:diamond_sword", 1, null));
        map.put(1, new Expect("minecraft:ender_pearl", 16, null));
        map.put(2, new Expect("minecraft:golden_apple", 8, null));
        map.put(3, new Expect("minecraft:splash_potion", 1, Potions.HEALING));
        map.put(4, new Expect("minecraft:splash_potion", 1, Potions.SWIFTNESS));
        map.put(8, new Expect("minecraft:totem_of_undying", 1, null));
        map.put(9, new Expect("minecraft:cobblestone", 64, null));
        map.put(OFFHAND, new Expect("minecraft:shield", 1, null));
        return map;
    }

    private static Map<Integer, Expect> totemInBackpackExpect() {
        Map<Integer, Expect> map = layoutExpect();
        map.remove(8);
        map.put(14, new Expect("minecraft:totem_of_undying", 1, null));
        return map;
    }

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder()
                .adjustSettings(s -> s.setGameMode(WorldCreationUiState.SelectedGameMode.SURVIVAL))
                .create()) {
            //? if >=26.4 {
            /*singleplayer.getConnection().waitForChunksRender();
            *///?} else if >=26.1 {
            /*singleplayer.getClientLevel().waitForChunksRender();
            *///?} else {
            singleplayer.getClientWorld().waitForChunksRender();
            //?}
            scenario(context, singleplayer.getServer(), "singleplayer");
        }

        try (TestDedicatedServerContext server = context.worldBuilder().createServer()) {
            //? if >=26.4 {
            /*try (TestDedicatedServerConnection connection = server.connect()) {
                connection.waitForChunksRender();
            *///?} else if >=26.1 {
            /*try (TestServerConnection connection = server.connect()) {
                connection.getClientLevel().waitForChunksRender();
            *///?} else {
            try (TestServerConnection connection = server.connect()) {
                connection.getClientWorld().waitForChunksRender();
            //?}
                scenario(context, server, "serwer");
            }
        }
    }

    private static void scenario(ClientGameTestContext context, TestServerContext server, String name) {
        context.runOnClient(mc -> {
            ModConfig config = ModConfig.get();
            config.clearLayout();
            config.delayTicks = 0;
            config.chatMessage = true;
        });

        give(context, server, LAYOUT);

        // Bez zapisu R nic nie robi.
        context.getInput().pressKey(AntyKostkaClient.arrangeKey);
        context.waitTicks(5);
        assertInventory(server, name + ": bez zapisu", layoutExpect());

        // Zapis przez okno pod klawiszem K.
        context.getInput().pressKey(AntyKostkaClient.openKey);
        context.waitForScreen(AntyKostkaScreen.class);
        context.clickScreenButton("antykostka.gui.save");
        context.waitTicks(2);
        context.takeScreenshot("antykostka-" + name + "-okno");
        context.setScreen(() -> null);

        // Kostka miesza pasek, R uklada natychmiast.
        give(context, server, SHUFFLED);
        showInventory(context, "antykostka-" + name + "-pomieszany");
        context.getInput().pressKey(AntyKostkaClient.arrangeKey);
        context.waitTicks(10);
        assertInventory(server, name + ": natychmiast", layoutExpect());
        showInventory(context, "antykostka-" + name + "-ulozony");

        // Z opoznieniem 100 ms miedzy ruchami.
        context.runOnClient(mc -> ModConfig.get().delayTicks = 2);
        give(context, server, SHUFFLED);
        context.getInput().pressKey(AntyKostkaClient.arrangeKey);
        context.waitTicks(60);
        assertInventory(server, name + ": z opoznieniem", layoutExpect());
        context.runOnClient(mc -> ModConfig.get().delayTicks = 0);

        // Totem w plecaku zostaje w plecaku, reszta paska sie uklada.
        give(context, server, TOTEM_IN_BACKPACK);
        context.getInput().pressKey(AntyKostkaClient.arrangeKey);
        context.waitTicks(10);
        assertInventory(server, name + ": plecak nietkniety", totemInBackpackExpect());

        // Drugie wcisniecie na ulozonym pasku nic nie zmienia.
        give(context, server, LAYOUT);
        context.getInput().pressKey(AntyKostkaClient.arrangeKey);
        context.waitTicks(10);
        assertInventory(server, name + ": juz ulozony", layoutExpect());
    }

    private static void give(ClientGameTestContext context, TestServerContext server, String[] entries) {
        server.runCommand("clear @a");
        for (String entry : entries) {
            server.runCommand("item replace entity @a " + entry);
        }
        context.waitTicks(10);
    }

    private static void showInventory(ClientGameTestContext context, String screenshot) {
        context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
        context.waitTicks(2);
        context.takeScreenshot(screenshot);
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    /** Sprawdza caly ekwipunek po stronie serwera, czyli to, co naprawde ma gracz. */
    private static void assertInventory(TestServerContext server, String label, Map<Integer, Expect> expected) {
        List<String> errors = server.computeOnServer(s -> {
            ServerPlayer player = s.getPlayerList().getPlayers().get(0);
            List<String> problems = new ArrayList<>();
            for (int i = 0; i < 36; i++) {
                check(problems, player.getInventory().getItem(i), expected.get(i), "slot " + i);
            }
            check(problems, player.getOffhandItem(), expected.get(OFFHAND), "druga reka");
            if (!player.containerMenu.getCarried().isEmpty()) problems.add("cos zostalo na kursorze");
            return problems;
        });
        if (!errors.isEmpty()) {
            throw new AssertionError(label + ": " + errors);
        }
        System.out.println("[AntyKostka test] OK: " + label);
    }

    private static void check(List<String> problems, ItemStack stack, Expect expect, String where) {
        if (expect == null) {
            if (!stack.isEmpty()) problems.add(where + ": powinien byc pusty, jest " + describe(stack));
            return;
        }
        String actual = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        if (!actual.equals(expect.id()) || stack.getCount() != expect.count()) {
            problems.add(where + ": jest " + describe(stack) + ", powinno byc " + expect.id() + " x" + expect.count());
            return;
        }
        if (expect.potion() != null) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            if (contents == null || !contents.is(expect.potion())) problems.add(where + ": zla mikstura");
        }
    }

    private static String describe(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + " x" + stack.getCount();
    }
}
