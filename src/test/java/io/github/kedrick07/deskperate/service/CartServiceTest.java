package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.CartItem;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.DeskSize;
import io.github.kedrick07.deskperate.model.Material;
import io.github.kedrick07.deskperate.persistence.CartRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartServiceTest {

    @TempDir
    Path directory;

    @Test
    void persistsSnapshotConfigurationQuantityAndSubtotal() throws IOException {
        CartRepository repository = new CartRepository(directory);
        PricingService pricing = new PricingService();
        CartService cart = new CartService(repository, pricing);
        DeskConfiguration configuration = new DeskConfiguration(Material.WALNUT, DeskSize.MEDIUM)
                .withAccessory(Accessory.CABLE_TRAY, true);
        byte[] snapshot = {1, 2, 3};

        cart.add(configuration, snapshot);
        cart.add(configuration, new byte[]{4, 5, 6});
        CartItem item = cart.items().getFirst();
        cart.setQuantity(item.id(), 3);

        CartService restored = new CartService(new CartRepository(directory), pricing);
        assertEquals(3, restored.itemCount());
        assertEquals(4740, restored.subtotalRm());
        assertEquals(configuration.accessories(), restored.items().getFirst().accessories());
        assertTrue(Files.isRegularFile(restored.snapshotPath(item.snapshotFileName())));

        restored.remove(item.id());
        assertTrue(restored.items().isEmpty());
        assertFalse(Files.exists(restored.snapshotPath(item.snapshotFileName())));
    }

    @Test
    void storesDifferentConfigurationsAsSeparateRows() throws IOException {
        CartService cart = new CartService(new CartRepository(directory), new PricingService());
        cart.add(new DeskConfiguration(), new byte[]{1});
        cart.add(new DeskConfiguration().withSize(DeskSize.LARGE), new byte[]{2});

        assertEquals(2, cart.items().size());
        assertEquals(3000, cart.subtotalRm());
    }
}
