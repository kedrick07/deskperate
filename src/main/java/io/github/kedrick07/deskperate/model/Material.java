package io.github.kedrick07.deskperate.model;

/**
 * Desk tabletop materials available in the configurator.
 */
public enum Material {
    OAK("Oak", "oak", "/images/accessories/display/oak.png"),
    WALNUT("Walnut", "walnut", "/images/accessories/display/walnut.png");

    private final String displayName;
    private final String resourceKey;
    private final String thumbnailPath;

    Material(String displayName, String resourceKey, String thumbnailPath) {
        this.displayName = displayName;
        this.resourceKey = resourceKey;
        this.thumbnailPath = thumbnailPath;
    }

    /** Returns the customer-facing material name. */
    public String displayName() {
        return displayName;
    }

    /** Returns the lower-case resource key for this material. */
    public String resourceKey() {
        return resourceKey;
    }

    /** Returns the classpath resource path of the material thumbnail. */
    public String thumbnailPath() {
        return thumbnailPath;
    }
}
