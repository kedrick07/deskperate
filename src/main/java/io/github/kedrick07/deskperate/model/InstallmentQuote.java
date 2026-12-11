package io.github.kedrick07.deskperate.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Clearly illustrative installment estimate for the checkout demo. */
public record InstallmentQuote(int termMonths, BigDecimal monthlyPaymentRm, String disclaimer) {
    public InstallmentQuote {
        Objects.requireNonNull(monthlyPaymentRm, "monthlyPaymentRm must not be null");
        Objects.requireNonNull(disclaimer, "disclaimer must not be null");
        if (termMonths < 1 || monthlyPaymentRm.signum() < 0) {
            throw new IllegalArgumentException("Term and monthly amount must be non-negative");
        }
    }
}
