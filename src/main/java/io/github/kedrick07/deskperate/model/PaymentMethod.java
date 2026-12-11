package io.github.kedrick07.deskperate.model;

/** Payment methods presented by the checkout demo. */
public enum PaymentMethod {
    FPX("Online banking (FPX)"),
    CARD("Credit or debit card"),
    EWALLET("E-wallet"),
    ATOME("Buy now, pay later (Atome)");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
