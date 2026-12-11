package io.github.kedrick07.deskperate.model;

import io.github.kedrick07.deskperate.service.PricingService;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeskConfigurationTest {

    private final PricingService pricing = new PricingService();

    @Test
    void defaultsToOakSmallAndUsesSizeAsBasePrice() {
        DeskConfiguration configuration = new DeskConfiguration();

        assertEquals(Material.OAK, configuration.material());
        assertEquals(DeskSize.SMALL, configuration.size());
        assertTrue(configuration.accessories().isEmpty());
        assertEquals(1200, pricing.totalPriceRm(configuration));
    }

    @Test
    void pricesAccessoriesInCatalogOrderAndMaterialHasNoSurcharge() {
        DeskConfiguration oak = new DeskConfiguration(
                Material.OAK,
                DeskSize.LARGE,
                EnumSet.of(Accessory.PC_MOUNT, Accessory.HEADPHONE_HOOK, Accessory.CUP_HOLDER)
        );
        DeskConfiguration walnut = new DeskConfiguration(Material.WALNUT, oak.size(), oak.accessories());

        assertEquals(2100, pricing.totalPriceRm(oak));
        assertEquals(pricing.totalPriceRm(oak), pricing.totalPriceRm(walnut));
        assertEquals(
                List.of(
                        new OrderLineItem("Large Desk", 1800),
                        new OrderLineItem("Headphone Hook", 50),
                        new OrderLineItem("Cup Holder", 50),
                        new OrderLineItem("PC Mount", 200)
                ),
                pricing.lineItems(oak)
        );
    }

    @Test
    void updatesAreImmutableAndAccessorySelectionDoesNotChangeMaterial() {
        DeskConfiguration original = new DeskConfiguration();
        DeskConfiguration walnutWithHook = original
                .withMaterial(Material.WALNUT)
                .withAccessory(Accessory.HEADPHONE_HOOK, true);

        assertEquals(Material.OAK, original.material());
        assertTrue(original.accessories().isEmpty());
        assertEquals(Material.WALNUT, walnutWithHook.material());
        assertTrue(walnutWithHook.accessories().contains(Accessory.HEADPHONE_HOOK));
        assertFalse(walnutWithHook.withAccessory(Accessory.HEADPHONE_HOOK, false)
                .accessories().contains(Accessory.HEADPHONE_HOOK));
    }

    @Test
    void combinedMonitorArmsUseDedicatedOverlayForEverySize() {
        for (DeskSize size : DeskSize.values()) {
            DeskConfiguration configuration = new DeskConfiguration(
                    Material.WALNUT,
                    size,
                    Set.of(Accessory.SINGLE_MONITOR_ARM, Accessory.DUAL_MONITOR_ARM)
            );
            assertTrue(configuration.hasCombinedMonitorArms());
            assertEquals(
                    "/images/accessories/" + size.resourceFolder() + "/triple_arm.png",
                    Accessory.combinedMonitorArmsPath(size)
            );
        }
    }

    @Test
    void resolvesMaterialSpecificOverlayPaths() {
        assertEquals(
                "/images/accessories/medium/cup_holder_oak.png",
                Accessory.CUP_HOLDER.overlayPath(DeskSize.MEDIUM, Material.OAK)
        );
        assertEquals(
                "/images/accessories/large/cup_holder_walnut.png",
                Accessory.CUP_HOLDER.overlayPath(DeskSize.LARGE, Material.WALNUT)
        );
        assertEquals(
                "/images/accessories/small/cable_tray.png",
                Accessory.CABLE_TRAY.overlayPath(DeskSize.SMALL, Material.WALNUT)
        );
    }

    @Test
    void rejectsNullSelectionValues() {
        assertThrows(NullPointerException.class, () -> new DeskConfiguration(null, DeskSize.SMALL, Set.of()));
        assertThrows(NullPointerException.class, () -> new DeskConfiguration(Material.OAK, null, Set.of()));
        assertThrows(NullPointerException.class, () -> new DeskConfiguration(Material.OAK, DeskSize.SMALL, null));
    }
}
