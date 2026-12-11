package io.github.kedrick07.deskperate.service;

import io.github.kedrick07.deskperate.model.InstallmentQuote;

/** Provider-neutral source of an installment estimate. */
public interface FinancingProvider {
    /** Returns an installment estimate for a total and term in months. */
    InstallmentQuote quote(int totalRm, int termMonths);
}
