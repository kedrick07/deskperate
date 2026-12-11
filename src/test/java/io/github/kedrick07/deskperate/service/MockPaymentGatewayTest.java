package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.PaymentMethod;
import io.github.kedrick07.deskperate.model.PaymentRequest;
import io.github.kedrick07.deskperate.model.PaymentStatus;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MockPaymentGatewayTest {

    @Test
    void simulatesConfiguredStatusWithoutNetworkCalls() throws Exception {
        MockPaymentGateway gateway = new MockPaymentGateway();
        gateway.setNextStatus(PaymentStatus.PENDING);

        var result = gateway.submit(new PaymentRequest("demo-order", 1200, PaymentMethod.FPX))
                .toCompletableFuture()
                .get(2, TimeUnit.SECONDS);

        assertEquals(PaymentStatus.PENDING, result.status());
        assertTrue(result.message().contains("No payment was taken"));
    }

    @Test
    void installmentQuoteIsExplicitlyIllustrativeArithmetic() {
        var quote = new MockFinancingProvider().quote(1000, 6);

        assertEquals(6, quote.termMonths());
        assertEquals("166.67", quote.monthlyPaymentRm().toPlainString());
        assertTrue(quote.disclaimer().contains("Not a credit offer"));
    }
}
