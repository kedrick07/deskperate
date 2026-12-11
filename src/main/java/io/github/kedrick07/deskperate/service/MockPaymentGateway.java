package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.PaymentRequest;
import io.github.kedrick07.deskperate.model.PaymentResult;
import io.github.kedrick07.deskperate.model.PaymentStatus;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReference;

/** Simulates payment outcomes without making network calls or taking payment. */
public final class MockPaymentGateway implements PaymentGateway {

    private final AtomicReference<PaymentStatus> nextStatus =
            new AtomicReference<>(PaymentStatus.SUCCEEDED);

    /** Sets the next simulated status; the following request defaults to success. */
    public void setNextStatus(PaymentStatus status) {
        Objects.requireNonNull(status, "status must not be null");
        nextStatus.set(status);
    }

    /** Submits an asynchronous simulated payment result. */
    @Override
    public CompletionStage<PaymentResult> submit(PaymentRequest request) {
        Objects.requireNonNull(request, "request must not be null");
        PaymentStatus status = nextStatus.getAndSet(PaymentStatus.SUCCEEDED);
        String message = switch (status) {
            case PENDING -> "Simulated payment is pending. No payment was taken.";
            case SUCCEEDED -> "Mock payment approved. No payment was taken.";
            case FAILED -> "Simulated payment failed. No payment was taken.";
        };
        return CompletableFuture.supplyAsync(
                () -> new PaymentResult(status, request.reference(), message),
                CompletableFuture.delayedExecutor(500, java.util.concurrent.TimeUnit.MILLISECONDS)
        );
    }
}
