package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.CartItem;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.persistence.CartRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

/** Coordinates cart operations and persists each successful change. */
public final class CartService {

    private final CartRepository repository;
    private final PricingService pricingService;
    private final List<Consumer<CartService>> listeners = new ArrayList<>();
    private List<CartItem> items;

    public CartService(CartRepository repository, PricingService pricingService) throws IOException {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.pricingService = Objects.requireNonNull(pricingService, "pricingService must not be null");
        this.items = new ArrayList<>(repository.load());
    }

    /** Returns an immutable snapshot of the current cart lines. */
    public List<CartItem> items() {
        return List.copyOf(items);
    }

    /** Returns the number of desk units currently in the cart. */
    public int itemCount() {
        return items.stream().mapToInt(CartItem::quantity).sum();
    }

    /** Returns the current subtotal in Malaysian Ringgit. */
    public int subtotalRm() {
        return items.stream().mapToInt(CartItem::linePriceRm).sum();
    }

    /** Adds a configuration or increments an identical line, then persists it. */
    public void add(DeskConfiguration configuration, byte[] snapshotPng) throws IOException {
        Objects.requireNonNull(configuration, "configuration must not be null");
        Objects.requireNonNull(snapshotPng, "snapshotPng must not be null");
        for (int i = 0; i < items.size(); i++) {
            CartItem current = items.get(i);
            if (current.matches(configuration)) {
                List<CartItem> updated = new ArrayList<>(items);
                updated.set(i, current.withQuantity(Math.addExact(current.quantity(), 1)));
                commit(updated);
                return;
            }
        }

        String id = UUID.randomUUID().toString();
        String snapshotName = id + ".png";
        CartItem added = new CartItem(
                id,
                configuration.material(),
                configuration.size(),
                configuration.accessories(),
                pricingService.totalPriceRm(configuration),
                1,
                snapshotName
        );
        repository.saveSnapshot(snapshotName, snapshotPng);
        List<CartItem> updated = new ArrayList<>(items);
        updated.add(added);
        try {
            commit(updated);
        } catch (IOException exception) {
            try {
                repository.deleteSnapshot(snapshotName);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
    }

    /** Updates a line quantity and persists the new cart. */
    public void setQuantity(String itemId, int quantity) throws IOException {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least one");
        }
        List<CartItem> updated = new ArrayList<>(items);
        int index = findIndex(itemId);
        updated.set(index, updated.get(index).withQuantity(quantity));
        commit(updated);
    }

    /** Removes a line, persists the cart, and deletes its preview image. */
    public void remove(String itemId) throws IOException {
        List<CartItem> updated = new ArrayList<>(items);
        CartItem removed = updated.remove(findIndex(itemId));
        commit(updated);
        repository.deleteSnapshot(removed.snapshotFileName());
    }

    /** Registers a listener called after a successful cart update. */
    public void addChangeListener(Consumer<CartService> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener must not be null"));
    }

    /** Resolves a validated snapshot filename within the cart data folder. */
    public java.nio.file.Path snapshotPath(String fileName) {
        return repository.snapshotPath(fileName);
    }

    private int findIndex(String itemId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id().equals(itemId)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Cart item not found: " + itemId);
    }

    private void commit(List<CartItem> updated) throws IOException {
        repository.save(updated);
        items = updated;
        for (Consumer<CartService> listener : List.copyOf(listeners)) {
            listener.accept(this);
        }
    }
}
