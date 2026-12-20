package pl.ykkxz.antykostka.core;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LayoutPlannerTest {
    private static ItemKey k(String id) {
        return new ItemKey(id, "");
    }

    private static ItemKey k(String id, String variant) {
        return new ItemKey(id, variant);
    }

    private static ItemKey[] slots() {
        return new ItemKey[LayoutPlanner.SLOTS];
    }

    private static ItemKey[] apply(ItemKey[] current, List<LayoutPlanner.Swap> swaps) {
        ItemKey[] out = current.clone();
        for (LayoutPlanner.Swap s : swaps) {
            ItemKey tmp = out[s.a()];
            out[s.a()] = out[s.b()];
            out[s.b()] = tmp;
        }
        return out;
    }

    @Test
    void alreadyArrangedProducesNoSwaps() {
        ItemKey[] cur = slots();
        cur[0] = k("sword");
        cur[1] = k("pearl");
        cur[20] = k("dirt");
        ItemKey[] target = slots();
        target[0] = k("sword");
        target[1] = k("pearl");
        assertTrue(LayoutPlanner.plan(cur, target).isEmpty());
    }

    @Test
    void movesItemIntoSavedSlot() {
        ItemKey[] cur = slots();
        cur[20] = k("sword");
        ItemKey[] target = slots();
        target[0] = k("sword");
        List<LayoutPlanner.Swap> swaps = LayoutPlanner.plan(cur, target);
        assertEquals(1, swaps.size());
        assertEquals(k("sword"), apply(cur, swaps)[0]);
    }

    @Test
    void swappedPairNeedsOneSwap() {
        ItemKey[] cur = slots();
        cur[0] = k("b");
        cur[1] = k("a");
        ItemKey[] target = slots();
        target[0] = k("a");
        target[1] = k("b");
        List<LayoutPlanner.Swap> swaps = LayoutPlanner.plan(cur, target);
        assertEquals(1, swaps.size());
        ItemKey[] result = apply(cur, swaps);
        assertEquals(k("a"), result[0]);
        assertEquals(k("b"), result[1]);
    }

    @Test
    void duplicateItemsFillEachSavedSlotOnce() {
        ItemKey[] cur = slots();
        cur[10] = k("pearl");
        cur[11] = k("pearl");
        cur[1] = k("sword");
        ItemKey[] target = slots();
        target[0] = k("sword");
        target[1] = k("pearl");
        target[2] = k("pearl");
        List<LayoutPlanner.Swap> swaps = LayoutPlanner.plan(cur, target);
        ItemKey[] result = apply(cur, swaps);
        assertEquals(k("sword"), result[0]);
        assertEquals(k("pearl"), result[1]);
        assertEquals(k("pearl"), result[2]);
        assertTrue(swaps.size() <= 3, "too many swaps: " + swaps);
        assertTrue(LayoutPlanner.plan(result, target).isEmpty());
    }

    @Test
    void prefersExactVariant() {
        ItemKey[] cur = slots();
        cur[9] = k("splash_potion", "Healing");
        cur[10] = k("splash_potion", "Speed");
        ItemKey[] target = slots();
        target[0] = k("splash_potion", "Speed");
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertEquals(k("splash_potion", "Speed"), result[0]);
    }

    @Test
    void fallsBackToSameItemWhenVariantMissing() {
        ItemKey[] cur = slots();
        cur[9] = k("sword", "Sharpness 4");
        ItemKey[] target = slots();
        target[0] = k("sword", "Sharpness 5");
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertEquals("sword", result[0].id());
    }

    @Test
    void sameItemDifferentVariantInPlaceIsKept() {
        ItemKey[] cur = slots();
        cur[0] = k("sword", "old name");
        ItemKey[] target = slots();
        target[0] = k("sword", "new name");
        assertTrue(LayoutPlanner.plan(cur, target).isEmpty());
    }

    @Test
    void missingItemIsSkipped() {
        ItemKey[] cur = slots();
        cur[9] = k("pearl");
        ItemKey[] target = slots();
        target[0] = k("gapple");
        target[1] = k("pearl");
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertNull(result[0]);
        assertEquals(k("pearl"), result[1]);
    }

    @Test
    void nullTargetIsIgnored() {
        ItemKey[] cur = slots();
        cur[3] = k("a");
        cur[30] = k("b");
        cur[36] = k("c");
        assertTrue(LayoutPlanner.plan(cur, slots()).isEmpty());
    }

    @Test
    void offhandRestored() {
        ItemKey[] cur = slots();
        cur[5] = k("totem");
        ItemKey[] target = slots();
        target[LayoutPlanner.OFFHAND] = k("totem");
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertEquals(k("totem"), result[LayoutPlanner.OFFHAND]);
    }

    @Test
    void doesNotStealFromCorrectSlot() {
        ItemKey[] cur = slots();
        cur[0] = k("pearl");
        ItemKey[] target = slots();
        target[0] = k("pearl");
        target[1] = k("pearl");
        assertTrue(LayoutPlanner.plan(cur, target).isEmpty());
    }

    @Test
    void hotbarGetsScarceItemFirst() {
        ItemKey[] cur = slots();
        cur[30] = k("pearl");
        ItemKey[] target = slots();
        target[9] = k("pearl");
        target[4] = k("pearl");
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertEquals(k("pearl"), result[4]);
    }

    @Test
    void fullyShuffledInventoryIsRestored() {
        ItemKey[] target = slots();
        for (int i = 0; i < LayoutPlanner.SLOTS; i++) {
            target[i] = k("item" + (i % 7), "v" + (i % 3));
        }
        ItemKey[] cur = target.clone();
        java.util.Random rnd = new java.util.Random(42);
        for (int i = cur.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            ItemKey t = cur[i];
            cur[i] = cur[j];
            cur[j] = t;
        }
        ItemKey[] result = apply(cur, LayoutPlanner.plan(cur, target));
        assertArrayEquals(target, result);
    }
}
