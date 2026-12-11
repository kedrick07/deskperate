package io.github.kedrick07.deskperate.model;

import java.util.Objects;

/** Optional desk accessories in fixed display and layer order. */
public enum Accessory {
    HEADPHONE_HOOK("Headphone Hook", 50, "headphone_hook", false, "/images/accessories/display/headphone_holder.png"),
    SINGLE_MONITOR_ARM("Single Monitor Arm", 150, "single_arm", false, "/images/accessories/display/single_arm.png"),
    DUAL_MONITOR_ARM("Dual Monitor Arm", 250, "dual_arm", false, "/images/accessories/display/dual_arm.png"),
    CUP_HOLDER("Cup Holder", 50, "cup_holder", true, "/images/accessories/display/cup_holder.png"),
    CABLE_TRAY("Cable Tray", 80, "cable_tray", false, "/images/accessories/display/cable_manager.png"),
    PC_MOUNT("PC Mount", 200, "pc_mount", false, "/images/accessories/display/pc_holder.png");

    public static final String COMBINED_MONITOR_ARMS_FILE = "triple_arm.png";

    private final String displayName;
    private final int priceRm;
    private final String assetKey;
    private final boolean materialSpecific;
    private final String thumbnailPath;

    Accessory(String displayName, int priceRm, String assetKey, boolean materialSpecific, String thumbnailPath) {
        this.displayName = displayName;
        this.priceRm = priceRm;
        this.assetKey = assetKey;
        this.materialSpecific = materialSpecific;
        this.thumbnailPath = thumbnailPath;
    }

    /** Returns the customer-facing accessory name. */
    public String displayName() {
        return displayName;
    }

    /** Returns the accessory price in Malaysian Ringgit. */
    public int priceRm() {
        return priceRm;
    }

    /** Returns the classpath resource path of the selection thumbnail. */
    public String thumbnailPath() {
        return thumbnailPath;
    }

    public static String combinedMonitorArmsPath(DeskSize size) {
        Objects.requireNonNull(size, "size must not be null");
        return "/images/accessories/" + size.resourceFolder() + "/" + COMBINED_MONITOR_ARMS_FILE;
    }

    /**
     * Resolves the classpath resource path for this accessory's preview overlay.
     */
    public String overlayPath(DeskSize size, Material material) {
        Objects.requireNonNull(size, "size must not be null");
        Objects.requireNonNull(material, "material must not be null");

        String fileName = materialSpecific
                ? assetKey + "_" + material.resourceKey() + ".png"
                : assetKey + ".png";
        return "/images/accessories/" + size.resourceFolder() + "/" + fileName;
    }
}
