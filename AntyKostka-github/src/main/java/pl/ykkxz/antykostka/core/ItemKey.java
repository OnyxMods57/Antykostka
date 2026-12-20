package pl.ykkxz.antykostka.core;

/**
 * Opis przedmiotu potrzebny do dopasowania: id przedmiotu i jego wariant
 * (nazwa, zaklecia), bez ilosci i zuzycia.
 */
public final class ItemKey {
    private final String id;
    private final String variant;

    public ItemKey(String id, String variant) {
        this.id = id;
        this.variant = variant;
    }

    public String id() {
        return id;
    }

    public String variant() {
        return variant;
    }

    public boolean sameItem(ItemKey other) {
        return other != null && id.equals(other.id);
    }

    public boolean sameVariant(ItemKey other) {
        return sameItem(other) && variant.equals(other.variant);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ItemKey && sameVariant((ItemKey) o);
    }

    @Override
    public int hashCode() {
        return 31 * id.hashCode() + variant.hashCode();
    }

    @Override
    public String toString() {
        return id + "[" + variant + "]";
    }
}
