package pl.ykkxz.antykostka.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Zamienia zamiane dwoch slotow na klikniecia typu SWAP w ekwipunku gracza.
 * SWAP z przyciskiem 0..8 zamienia slot z paskiem, z przyciskiem 40 z druga reka.
 */
public final class ClickPlan {
    public static final int OFFHAND_BUTTON = 40;
    /** Slot paska uzywany jako schowek przy zamianie dwoch slotow plecaka. */
    public static final int TEMP_HOTBAR = 8;

    public static final class Click {
        private final int menuSlot;
        private final int button;

        public Click(int menuSlot, int button) {
            this.menuSlot = menuSlot;
            this.button = button;
        }

        public int menuSlot() {
            return menuSlot;
        }

        public int button() {
            return button;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Click && ((Click) o).menuSlot == menuSlot && ((Click) o).button == button;
        }

        @Override
        public int hashCode() {
            return 31 * menuSlot + button;
        }

        @Override
        public String toString() {
            return "Click[" + menuSlot + ", " + button + "]";
        }
    }

    private ClickPlan() {
    }

    public static List<Click> forSwap(int a, int b) {
        if (a == b) return Collections.emptyList();
        if (isHotbar(b)) return Collections.singletonList(new Click(menuSlot(a), b));
        if (isHotbar(a)) return Collections.singletonList(new Click(menuSlot(b), a));
        if (b == LayoutPlanner.OFFHAND) return Collections.singletonList(new Click(menuSlot(a), OFFHAND_BUTTON));
        if (a == LayoutPlanner.OFFHAND) return Collections.singletonList(new Click(menuSlot(b), OFFHAND_BUTTON));
        return Arrays.asList(
                new Click(menuSlot(a), TEMP_HOTBAR),
                new Click(menuSlot(b), TEMP_HOTBAR),
                new Click(menuSlot(a), TEMP_HOTBAR)
        );
    }

    /** Indeks wewnetrzny na numer slotu w InventoryMenu. */
    public static int menuSlot(int index) {
        if (isHotbar(index)) return 36 + index;
        if (index == LayoutPlanner.OFFHAND) return 45;
        return index;
    }

    public static int indexOfMenuSlot(int menuSlot) {
        if (menuSlot >= 36 && menuSlot <= 44) return menuSlot - 36;
        if (menuSlot == 45) return LayoutPlanner.OFFHAND;
        return menuSlot;
    }

    private static boolean isHotbar(int index) {
        return index >= 0 && index <= 8;
    }
}
