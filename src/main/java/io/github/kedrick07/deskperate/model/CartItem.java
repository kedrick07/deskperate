package io.github.kedrick07.deskperate.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/** Immutable priced cart line with a snapshot of its finished desk. */
public record CartItem(
        String id,
        Material material,
        DeskSize size,
        Set<Accessory> accessories,
        int unitPriceRm,
        int quantity,
        String snapshotFileName
) {

    public CartItem {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(material, "material must not be null");
        Objects.requireNonNull(size, "size must not be null");
        Objects.requireNonNull(accessories, "accessories must not be null");
        Objects.requireNonNull(snapshotFileName, "snapshotFileName must not be null");
        if (id.isBlank() || unitPriceRm < 0 || quantity < 1) {
            throw new IllegalArgumentException("Cart item id, price, and quantity must be valid");
        }
        if (!snapshotFileName.matches("[0-9a-fA-F-]+\\.png")) {
            throw new IllegalArgumentException("Snapshot file name must be a generated PNG name");
        }
        EnumSet<Accessory> copy = accessories.isEmpty()
                ? EnumSet.noneOf(Accessory.class)
                : EnumSet.copyOf(accessories);
        accessories = Collections.unmodifiableSet(copy);
    }

    /** Returns unit price multiplied by quantity with overflow detection. */
    public int linePriceRm() {
        return Math.multiplyExact(unitPriceRm, quantity);
    }

    /** Returns a copy with a different positive quantity. */
    public CartItem withQuantity(int newQuantity) {
        return new CartItem(id, material, size, accessories, unitPriceRm, newQuantity, snapshotFileName);
    }

    /** Checks whether this line describes the same selected desk options. */
    public boolean matches(DeskConfiguration configuration) {
        return material == configuration.material()
                && size == configuration.size()
                && accessories.equals(configuration.accessories());
    }
}
