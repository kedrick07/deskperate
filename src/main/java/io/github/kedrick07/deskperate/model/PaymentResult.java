package io.github.kedrick07.deskperate.model;

import java.util.Objects;

/** Provider-neutral outcome returned from a payment attempt. */
public record PaymentResult(PaymentStatus status, String reference, String message) {
    public PaymentResult {
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(reference, "reference must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }
}
