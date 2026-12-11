package io.github.kedrick07.deskperate.model;

/**
 * Available desk dimensions and their base prices in Malaysian Ringgit (RM).
 */
public enum DeskSize {
    SMALL("Small", 1200, "small"),
    MEDIUM("Medium", 1500, "medium"),
    LARGE("Large", 1800, "large");

    private final String displayName;
    private final int priceRm;
    private final String resourceFolder;

    DeskSize(String displayName, int priceRm, String resourceFolder) {
        this.displayName = displayName;
        this.priceRm = priceRm;
        this.resourceFolder = resourceFolder;
    }

    /** Returns the customer-facing size name. */
    public String displayName() {
        return displayName;
    }

    /** Returns the base desk price in Malaysian Ringgit. */
    public int priceRm() {
        return priceRm;
    }

    /** Returns the lower-case resource folder for this size. */
    public String resourceFolder() {
        return resourceFolder;
    }
}
