package pl.ykkxz.antykostka.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClickPlanTest {
    /** Symuluje klikniecia SWAP w ekwipunku gracza na wewnetrznych indeksach slotow. */
    private static int[] simulate(int[] inv, List<ClickPlan.Click> clicks) {
        int[] out = inv.clone();
        for (ClickPlan.Click c : clicks) {
            int slot = ClickPlan.indexOfMenuSlot(c.menuSlot());
            int other = c.button() == ClickPlan.OFFHAND_BUTTON ? LayoutPlanner.OFFHAND : c.button();
            assertTrue(other >= 0 && other <= 8 || other == LayoutPlanner.OFFHAND, "bad button " + c.button());
            int tmp = out[slot];
            out[slot] = out[other];
            out[other] = tmp;
        }
        return out;
    }

    private static int[] distinct() {
        int[] inv = new int[LayoutPlanner.SLOTS];
        for (int i = 0; i < inv.length; i++) inv[i] = 100 + i;
        return inv;
    }

    @Test
    void menuSlotMapping() {
        assertEquals(36, ClickPlan.menuSlot(0));
        assertEquals(44, ClickPlan.menuSlot(8));
        assertEquals(9, ClickPlan.menuSlot(9));
        assertEquals(35, ClickPlan.menuSlot(35));
        assertEquals(45, ClickPlan.menuSlot(LayoutPlanner.OFFHAND));
        for (int i = 0; i < LayoutPlanner.SLOTS; i++) {
            assertEquals(i, ClickPlan.indexOfMenuSlot(ClickPlan.menuSlot(i)));
        }
    }

    @Test
    void sameSlotIsNoClicks() {
        assertTrue(ClickPlan.forSwap(5, 5).isEmpty());
    }

    @Test
    void hotbarSwapIsOneClick() {
        assertEquals(List.of(new ClickPlan.Click(20, 3)), ClickPlan.forSwap(20, 3));
        assertEquals(1, ClickPlan.forSwap(3, 20).size());
    }

    @Test
    void offhandSwapUsesButton40() {
        assertEquals(List.of(new ClickPlan.Click(20, 40)), ClickPlan.forSwap(20, LayoutPlanner.OFFHAND));
        assertEquals(1, ClickPlan.forSwap(LayoutPlanner.OFFHAND, 20).size());
        assertEquals(1, ClickPlan.forSwap(LayoutPlanner.OFFHAND, 2).size());
    }

    @Test
    void mainToMainUsesThreeClicksAndRestoresTemp() {
        List<ClickPlan.Click> clicks = ClickPlan.forSwap(10, 20);
        assertEquals(3, clicks.size());
        int[] before = distinct();
        int[] after = simulate(before, clicks);
        assertEquals(before[20], after[10]);
        assertEquals(before[10], after[20]);
        for (int i = 0; i < before.length; i++) {
            if (i != 10 && i != 20) assertEquals(before[i], after[i], "slot " + i + " changed");
        }
    }

    @Test
    void everyPairSwapsExactlyThoseTwoSlots() {
        for (int a = 0; a < LayoutPlanner.SLOTS; a++) {
            for (int b = 0; b < LayoutPlanner.SLOTS; b++) {
                int[] before = distinct();
                int[] after = simulate(before, ClickPlan.forSwap(a, b));
                int[] expected = before.clone();
                expected[a] = before[b];
                expected[b] = before[a];
                assertArrayEquals(expected, after, "swap " + a + "<->" + b);
            }
        }
    }
}
