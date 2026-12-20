package pl.ykkxz.antykostka;

import com.google.gson.JsonElement;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import pl.ykkxz.antykostka.core.ItemKey;
import pl.ykkxz.antykostka.core.LayoutPlanner;
//? if >=1.16 {
import com.mojang.serialization.JsonOps;
//?} else {
/*import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
*///?}
//? if >=1.20.5 {
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
//?}

/** Zamiana przedmiotow z gry na opisy do porownywania i zapisu. */
public final class ItemKeys {
    private ItemKeys() {
    }

    public static ItemKey of(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        String id = Compat.itemId(stack.getItem());
        return new ItemKey(id, stack.getHoverName().getString() + "|" + enchantments(stack));
    }

    private static String enchantments(ItemStack stack) {
        //? if >=1.20.5 {
        List<String> parts = new ArrayList<>();
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
            parts.add(entry.getKey().getRegisteredName() + "=" + entry.getIntValue());
        }
        Collections.sort(parts);
        return String.join(",", parts);
        //?} else {
        /*return stack.getEnchantmentTags().toString();
        *///?}
    }

    /**
     * Obecny pasek gracza w formacie planera. Pozostale sloty zostaja puste,
     * wiec planer zamienia przedmioty tylko miedzy slotami paska.
     */
    public static ItemKey[] currentHotbar(Player player) {
        ItemKey[] keys = new ItemKey[LayoutPlanner.SLOTS];
        for (int i = 0; i < ModConfig.HOTBAR; i++) {
            keys[i] = of(Compat.inventoryItem(player, i));
        }
        return keys;
    }

    /** Pelny zapis przedmiotu do podgladu w oknie (zaklecia, kolor mikstury). */
    public static JsonElement encode(ItemStack stack) {
        try {
            //? if >=1.20.5 {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return null;
            return ItemStack.CODEC.encodeStart(RegistryOps.create(JsonOps.INSTANCE, mc.level.registryAccess()), stack)
                    .result().orElse(null);
            //?} else if >=1.16 {
            /*return ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, stack).result().orElse(null);
            *///?} else {
            /*return new JsonPrimitive(stack.save(new CompoundTag()).toString());
            *///?}
        } catch (Exception e) {
            return null;
        }
    }

    public static ItemStack decode(JsonElement json) {
        if (json == null) return ItemStack.EMPTY;
        try {
            //? if >=1.20.5 {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return ItemStack.EMPTY;
            return ItemStack.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, mc.level.registryAccess()), json)
                    .result().orElse(ItemStack.EMPTY);
            //?} else if >=1.16 {
            /*return ItemStack.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(ItemStack.EMPTY);
            *///?} else {
            /*if (!json.isJsonPrimitive()) return ItemStack.EMPTY;
            return ItemStack.of(TagParser.parseTag(json.getAsString()));
            *///?}
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }
}
