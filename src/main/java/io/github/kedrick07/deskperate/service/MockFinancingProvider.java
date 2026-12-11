package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.InstallmentQuote;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Produces a no-interest arithmetic example, not a financing offer. */
public final class MockFinancingProvider implements FinancingProvider {

    /** Calculates a no-interest arithmetic estimate for the selected term. */
    @Override
    public InstallmentQuote quote(int totalRm, int termMonths) {
        if (totalRm < 0 || termMonths < 1) {
            throw new IllegalArgumentException("Total must be non-negative and term must be positive");
        }
        BigDecimal monthly = BigDecimal.valueOf(totalRm)
                .divide(BigDecimal.valueOf(termMonths), 2, RoundingMode.HALF_UP);
        return new InstallmentQuote(
                termMonths,
                monthly,
                "Illustrative only: simple division with no fees or interest. Not a credit offer."
        );
    }
}
