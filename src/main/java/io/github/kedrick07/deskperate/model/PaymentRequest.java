package io.github.kedrick07.deskperate.model;

import java.util.Objects;

/** Minimal provider-neutral payment request in whole Malaysian Ringgit. */
public record PaymentRequest(String reference, int amountRm, PaymentMethod method) {
    public PaymentRequest {
        Objects.requireNonNull(reference, "reference must not be null");
        Objects.requireNonNull(method, "method must not be null");
        if (reference.isBlank() || amountRm < 1) {
            throw new IllegalArgumentException("Payment reference and amount must be valid");
        }
    }
}
