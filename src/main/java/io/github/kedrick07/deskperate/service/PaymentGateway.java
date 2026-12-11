package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.PaymentRequest;
import io.github.kedrick07.deskperate.model.PaymentResult;

import java.util.concurrent.CompletionStage;

/** Provider-neutral asynchronous payment boundary. */
public interface PaymentGateway {
    /** Submits a payment request and completes with its provider-neutral status. */
    CompletionStage<PaymentResult> submit(PaymentRequest request);
}
