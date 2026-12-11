package io.github.kedrick07.deskperate.model;

/**
 * Immutable line item representing a priced selection in an order summary.
 */
public record OrderLineItem(String label, int priceRm) {
}
