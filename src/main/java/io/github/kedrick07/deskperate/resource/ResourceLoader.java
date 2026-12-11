package io.github.kedrick07.deskperate.resource;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.DeskSize;
import io.github.kedrick07.deskperate.model.Material;
import javafx.scene.image.Image;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralized classpath image loader and cache for backgrounds, desks,
 * thumbnails, and accessory overlays.
 */
public class ResourceLoader {

    private static final String HOME_BG_PATH = "/images/backgrounds/homepage_bg.png";
    private static final String CONFIGURATOR_BG_PATH = "/images/backgrounds/gui_bg.png";
    private static final String PREVIEW_ROOM_BG_PATH = "/images/backgrounds/background.png";
    private static final String LOGO_PATH = "/images/logo/deskperate_logo.png";

    private final Map<String, Image> cache = new ConcurrentHashMap<>();

    /** Loads and caches one required classpath image. */
    public Image load(String resourcePath) {
        Objects.requireNonNull(resourcePath, "resourcePath must not be null");
        return cache.computeIfAbsent(resourcePath, path -> {
            URL url = ResourceLoader.class.getResource(path);
            if (url == null) {
                throw new IllegalStateException("Image resource not found on classpath: " + path);
            }
            Image image = new Image(url.toExternalForm());
            if (image.isError()) {
                throw new IllegalStateException("Failed to decode image resource: " + path, image.getException());
            }
            return image;
        });
    }

    /** Returns every image path defined by the typed desk catalog. */
    public List<String> catalogPaths() {
        LinkedHashSet<String> paths = new LinkedHashSet<>();
        paths.add(HOME_BG_PATH);
        paths.add(CONFIGURATOR_BG_PATH);
        paths.add(PREVIEW_ROOM_BG_PATH);
        paths.add(LOGO_PATH);
        for (Material material : Material.values()) {
            paths.add(material.thumbnailPath());
        }
        for (DeskSize size : DeskSize.values()) {
            for (Material material : Material.values()) {
                paths.add("/images/desks/" + size.resourceFolder() + "/" + material.resourceKey() + ".png");
            }
            paths.add(Accessory.combinedMonitorArmsPath(size));
            for (Accessory accessory : Accessory.values()) {
                paths.add(accessory.thumbnailPath());
                for (Material material : Material.values()) {
                    paths.add(accessory.overlayPath(size, material));
                }
            }
        }
        return List.copyOf(paths);
    }

    /** Loads the cleaned home background. */
    public Image homeBackground() {
        return load(HOME_BG_PATH);
    }

    /** Loads the cleaned configurator background. */
    public Image configuratorBackground() {
        return load(CONFIGURATOR_BG_PATH);
    }

    /** Loads the room image used by the layered product preview. */
    public Image previewRoomBackground() {
        return load(PREVIEW_ROOM_BG_PATH);
    }

    /** Loads the transparent Deskperate wordmark asset. */
    public Image logo() {
        return load(LOGO_PATH);
    }

    /** Loads a material selection thumbnail. */
    public Image materialThumbnail(Material material) {
        return load(material.thumbnailPath());
    }

    /** Loads an accessory selection thumbnail. */
    public Image accessoryThumbnail(Accessory accessory) {
        return load(accessory.thumbnailPath());
    }

    /** Loads the desk image for a size and material combination. */
    public Image deskImage(DeskSize size, Material material) {
        Objects.requireNonNull(size, "size must not be null");
        Objects.requireNonNull(material, "material must not be null");
        String path = "/images/desks/" + size.resourceFolder() + "/" + material.resourceKey() + ".png";
        return load(path);
    }

    /**
     * Resolves the ordered overlay images to layer on top of the desk for the
     * given configuration, substituting the triple-arm composite when both
     * single and dual monitor arms are active.
     */
    public List<Image> accessoryOverlays(DeskConfiguration config) {
        Objects.requireNonNull(config, "config must not be null");

        List<Image> overlays = new ArrayList<>();
        boolean combinedArms = config.hasCombinedMonitorArms();

        for (Accessory accessory : config.accessories()) {
            if (combinedArms && (accessory == Accessory.SINGLE_MONITOR_ARM || accessory == Accessory.DUAL_MONITOR_ARM)) {
                continue;
            }
            overlays.add(load(accessory.overlayPath(config.size(), config.material())));
        }

        if (combinedArms) {
            overlays.add(load(Accessory.combinedMonitorArmsPath(config.size())));
        }

        return overlays;
    }
}
