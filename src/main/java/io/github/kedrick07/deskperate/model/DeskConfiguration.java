package io.github.kedrick07.deskperate.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable snapshot of a desk selection.
 *
 * @param material selected tabletop material
 * @param size selected desk size
 * @param accessories selected optional accessories
 */
public record DeskConfiguration(Material material, DeskSize size, Set<Accessory> accessories) {

    public DeskConfiguration {
        Objects.requireNonNull(material, "material must not be null");
        Objects.requireNonNull(size, "size must not be null");
        Objects.requireNonNull(accessories, "accessories must not be null");
        EnumSet<Accessory> copy = accessories.isEmpty()
                ? EnumSet.noneOf(Accessory.class)
                : EnumSet.copyOf(accessories);
        accessories = Collections.unmodifiableSet(copy);
    }

    public DeskConfiguration() {
        this(Material.OAK, DeskSize.SMALL, Set.of());
    }

    /** Creates an empty configuration with the supplied material and size. */
    public DeskConfiguration(Material material, DeskSize size) {
        this(material, size, Set.of());
    }

    /** Returns a copy with the supplied material. */
    public DeskConfiguration withMaterial(Material selectedMaterial) {
        return new DeskConfiguration(selectedMaterial, size, accessories);
    }

    /** Returns a copy with the supplied size. */
    public DeskConfiguration withSize(DeskSize selectedSize) {
        return new DeskConfiguration(material, selectedSize, accessories);
    }

    /** Returns a copy with one accessory selected or removed. */
    public DeskConfiguration withAccessory(Accessory accessory, boolean selected) {
        Objects.requireNonNull(accessory, "accessory must not be null");
        EnumSet<Accessory> updated = accessories.isEmpty()
                ? EnumSet.noneOf(Accessory.class)
                : EnumSet.copyOf(accessories);
        if (selected) {
            updated.add(accessory);
        } else {
            updated.remove(accessory);
        }
        return new DeskConfiguration(material, size, updated);
    }

    /** Reports whether the preview should use the combined monitor-arm overlay. */
    public boolean hasCombinedMonitorArms() {
        return accessories.contains(Accessory.SINGLE_MONITOR_ARM)
                && accessories.contains(Accessory.DUAL_MONITOR_ARM);
    }
}
