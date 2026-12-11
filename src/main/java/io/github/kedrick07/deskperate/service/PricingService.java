package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.OrderLineItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Calculates price totals from the typed desk and accessory catalog. */
public final class PricingService {

    /**
     * Returns the current configuration price in Malaysian Ringgit.
     * Oak and Walnut have equal prices in the approved catalog.
     */
    public int totalPriceRm(DeskConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        return configuration.size().priceRm()
                + configuration.accessories().stream().mapToInt(Accessory::priceRm).sum();
    }

    /** Returns the priced desk and accessory rows in catalog order. */
    public List<OrderLineItem> lineItems(DeskConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        List<OrderLineItem> items = new ArrayList<>();
        items.add(new OrderLineItem(
                configuration.size().displayName() + " Desk",
                configuration.size().priceRm()
        ));
        for (Accessory accessory : Accessory.values()) {
            if (configuration.accessories().contains(accessory)) {
                items.add(new OrderLineItem(accessory.displayName(), accessory.priceRm()));
            }
        }
        return List.copyOf(items);
    }
}
