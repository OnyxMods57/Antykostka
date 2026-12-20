package pl.ykkxz.antykostka;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import pl.ykkxz.antykostka.core.ItemKey;
import pl.ykkxz.antykostka.core.LayoutPlanner;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
//? if >=1.17 {
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
//?} else {
/*import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
*///?}

/** Ustawienia i zapisany uklad paska, trzymane w config/antykostka.json. */
public final class ModConfig {
    //? if >=1.17 {
    private static final Logger LOGGER = LoggerFactory.getLogger("antykostka");
    //?} else {
    /*private static final Logger LOGGER = LogManager.getLogger("antykostka");
    *///?}
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    /** Liczba slotow paska. AntyKostka dziala tylko na nich. */
    public static final int HOTBAR = 9;
    /** Dostepne opoznienia w tickach (1 tick = 50 ms). */
    public static final int[] DELAYS = {0, 1, 2, 3, 4, 6, 10};

    public static final class SavedSlot {
        public String id;
        public String variant;
        public int count;
        public JsonElement stack;

        public ItemKey key() {
            return new ItemKey(id, variant == null ? "" : variant);
        }
    }

    public int delayTicks = 0;
    public boolean chatMessage = true;
    public SavedSlot[] slots = new SavedSlot[HOTBAR];

    private static ModConfig instance;

    public static ModConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("antykostka.json");
    }

    private static ModConfig load() {
        ModConfig config = null;
        Path file = path();
        if (Files.exists(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                config = GSON.fromJson(reader, ModConfig.class);
            } catch (IOException | RuntimeException e) {
                LOGGER.warn("Nie udalo sie wczytac {}", file, e);
            }
        }
        if (config == null) config = new ModConfig();
        config.fix();
        return config;
    }

    private void fix() {
        if (delayTicks < 0) delayTicks = 0;
        if (delayTicks > 20) delayTicks = 20;
        SavedSlot[] fixed = new SavedSlot[HOTBAR];
        if (slots != null) {
            for (int i = 0; i < Math.min(slots.length, fixed.length); i++) {
                SavedSlot slot = slots[i];
                fixed[i] = slot != null && slot.id != null ? slot : null;
            }
        }
        slots = fixed;
    }

    public void save() {
        Path file = path();
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            LOGGER.warn("Nie udalo sie zapisac {}", file, e);
        }
    }

    public boolean hasLayout() {
        for (SavedSlot slot : slots) {
            if (slot != null) return true;
        }
        return false;
    }

    /** Zapisuje obecny pasek gracza jako uklad. */
    public void saveLayoutFrom(Player player) {
        for (int i = 0; i < HOTBAR; i++) {
            ItemStack stack = Compat.inventoryItem(player, i);
            ItemKey key = ItemKeys.of(stack);
            if (key == null) {
                slots[i] = null;
                continue;
            }
            SavedSlot slot = new SavedSlot();
            slot.id = key.id();
            slot.variant = key.variant();
            slot.count = stack.getCount();
            slot.stack = ItemKeys.encode(stack);
            slots[i] = slot;
        }
        save();
    }

    public void clearLayout() {
        slots = new SavedSlot[HOTBAR];
        save();
    }

    /** Uklad docelowy dla planera: tylko sloty paska, reszta pusta. */
    public ItemKey[] targets() {
        ItemKey[] keys = new ItemKey[LayoutPlanner.SLOTS];
        for (int i = 0; i < HOTBAR; i++) {
            if (slots[i] != null) keys[i] = slots[i].key();
        }
        return keys;
    }

    public int nextDelay() {
        for (int d : DELAYS) {
            if (d > delayTicks) return d;
        }
        return DELAYS[0];
    }
}
