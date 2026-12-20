package pl.ykkxz.antykostka;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
//? if >=26.1 {
/*import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.world.inventory.ContainerInput;
*///?} else {
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.world.inventory.ClickType;
//?}
//? if >=1.19.3 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {
/*import net.minecraft.core.Registry;
*///?}
//? if <1.19 {
/*import net.minecraft.network.chat.TranslatableComponent;
*///?}

/** Miejsca, w ktorych API Minecrafta rozni sie miedzy wersjami. */
public final class Compat {
    private Compat() {
    }

    public static KeyMapping registerKey(String name, int key) {
        //? if >=1.21.9 {
        /*KeyMapping mapping = new KeyMapping(name, key, category());
        *///?} else {
        KeyMapping mapping = new KeyMapping(name, InputConstants.Type.KEYSYM, key, "key.categories.antykostka");
        //?}
        //? if >=26.1 {
        /*return KeyMappingHelper.registerKeyMapping(mapping);
        *///?} else {
        return KeyBindingHelper.registerKeyBinding(mapping);
        //?}
    }

    //? if >=1.21.9 {
    /*private static KeyMapping.Category category;

    private static KeyMapping.Category category() {
        if (category == null) {
            category = KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("antykostka", "main"));
        }
        return category;
    }
    *///?}

    /** Tekst z pliku tlumaczen. */
    public static Component tr(String key, Object... args) {
        //? if >=1.19 {
        return Component.translatable(key, args);
        //?} else {
        /*return new TranslatableComponent(key, args);
        *///?}
    }

    /** Nazwa klawisza do wstawienia w tekst. Przed 1.16 gra podaje litery malymi znakami. */
    public static Object keyName(KeyMapping key) {
        //? if >=1.16 {
        return key.getTranslatedKeyMessage();
        //?} else {
        /*return key.getTranslatedKeyMessage().toUpperCase(java.util.Locale.ROOT);
        *///?}
    }

    /** Przedmiot z ekwipunku gracza (0..8 to pasek). */
    public static ItemStack inventoryItem(Player player, int slot) {
        //? if >=1.17 {
        return player.getInventory().getItem(slot);
        //?} else {
        /*return player.inventory.getItem(slot);
        *///?}
    }

    /** Przedmiot trzymany na kursorze. */
    public static ItemStack carried(Player player) {
        //? if >=1.17 {
        return player.containerMenu.getCarried();
        //?} else {
        /*return player.inventory.getCarried();
        *///?}
    }

    public static void swapClick(Minecraft mc, int containerId, int menuSlot, int button) {
        //? if >=26.1 {
        /*mc.gameMode.handleContainerInput(containerId, menuSlot, button, ContainerInput.SWAP, mc.player);
        *///?} else {
        mc.gameMode.handleInventoryMouseClick(containerId, menuSlot, button, ClickType.SWAP, mc.player);
        //?}
    }

    public static void message(Player player, Component text, boolean actionBar) {
        //? if >=26.1 {
        /*if (actionBar) player.sendOverlayMessage(text);
        else player.sendSystemMessage(text);
        *///?} else {
        player.displayClientMessage(text, actionBar);
        //?}
    }

    public static void openScreen(Minecraft mc, Screen screen) {
        //? if >=26.2 {
        /*mc.setScreenAndShow(screen);
        *///?} else {
        mc.setScreen(screen);
        //?}
    }

    public static String itemId(Item item) {
        //? if >=1.19.3 {
        return BuiltInRegistries.ITEM.getKey(item).toString();
        //?} else {
        /*return Registry.ITEM.getKey(item).toString();
        *///?}
    }

    public static Item itemById(String id) {
        ResourceLocation location = id == null ? null : ResourceLocation.tryParse(id);
        if (location == null) return Items.AIR;
        //? if >=1.21.2 {
        return BuiltInRegistries.ITEM.getValue(location);
        //?} else if >=1.19.3 {
        /*return BuiltInRegistries.ITEM.get(location);
        *///?} else {
        /*return Registry.ITEM.get(location);
        *///?}
    }
}
