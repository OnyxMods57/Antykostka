package pl.ykkxz.antykostka.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Wylicza liste zamian slotow, ktora przywraca zapisany uklad ekwipunku.
 * Indeksy: 0..8 pasek, 9..35 plecak, 36 druga reka.
 */
public final class LayoutPlanner {
    public static final int SLOTS = 37;
    public static final int OFFHAND = 36;

    /** Kolejnosc wypelniania: najpierw pasek, potem druga reka, na koncu plecak. */
    private static final int[] ORDER = buildOrder();

    public static final class Swap {
        private final int a;
        private final int b;

        public Swap(int a, int b) {
            this.a = a;
            this.b = b;
        }

        public int a() {
            return a;
        }

        public int b() {
            return b;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Swap && ((Swap) o).a == a && ((Swap) o).b == b;
        }

        @Override
        public int hashCode() {
            return 31 * a + b;
        }

        @Override
        public String toString() {
            return "Swap[" + a + ", " + b + "]";
        }
    }

    private LayoutPlanner() {
    }

    public static List<Swap> plan(ItemKey[] current, ItemKey[] target) {
        ItemKey[] cur = current.clone();
        boolean[] locked = new boolean[SLOTS];
        List<Swap> swaps = new ArrayList<>();

        for (int i = 0; i < SLOTS; i++) {
            if (target[i] != null && target[i].sameVariant(cur[i])) {
                locked[i] = true;
            }
        }

        // Pierwsze przejscie: dokladnie ten sam wariant.
        for (int i : ORDER) {
            if (target[i] == null || locked[i]) continue;
            int source = findSource(cur, target, locked, i, true);
            if (source >= 0) {
                swap(cur, swaps, i, source);
                locked[i] = true;
            }
        }

        // Drugie przejscie: ten sam przedmiot, inny wariant.
        for (int i : ORDER) {
            if (target[i] == null || locked[i]) continue;
            if (target[i].sameItem(cur[i])) {
                locked[i] = true;
                continue;
            }
            int source = findSource(cur, target, locked, i, false);
            if (source >= 0) {
                swap(cur, swaps, i, source);
                locked[i] = true;
            }
        }
        return swaps;
    }

    private static int findSource(ItemKey[] cur, ItemKey[] target, boolean[] locked, int slot, boolean exact) {
        int best = -1;
        int bestScore = -1;
        for (int s : ORDER) {
            if (s == slot || locked[s] || cur[s] == null) continue;
            boolean match = exact ? target[slot].sameVariant(cur[s]) : target[slot].sameItem(cur[s]);
            if (!match) continue;
            // Lepiej zabrac przedmiot z miejsca, ktore go nie potrzebuje.
            int score;
            if (target[s] == null) score = 2;
            else if (!target[s].sameItem(cur[s])) score = 1;
            else score = 0;
            if (score > bestScore) {
                best = s;
                bestScore = score;
            }
        }
        return best;
    }

    private static void swap(ItemKey[] cur, List<Swap> swaps, int a, int b) {
        ItemKey tmp = cur[a];
        cur[a] = cur[b];
        cur[b] = tmp;
        swaps.add(new Swap(a, b));
    }

    private static int[] buildOrder() {
        int[] order = new int[SLOTS];
        int n = 0;
        for (int i = 0; i <= 8; i++) order[n++] = i;
        order[n++] = OFFHAND;
        for (int i = 9; i <= 35; i++) order[n++] = i;
        return order;
    }
}
