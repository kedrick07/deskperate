package io.github.kedrick07.deskperate.viewmodel;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.DeskSize;
import io.github.kedrick07.deskperate.model.Material;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.Objects;

/** Holds observable selection state and actions for the configurator views. */
public final class ConfiguratorViewModel {

    private final ObjectProperty<DeskConfiguration> configuration =
            new SimpleObjectProperty<>(this, "configuration", new DeskConfiguration());

    /** Exposes immutable configuration snapshots for JavaFX bindings. */
    public ReadOnlyObjectProperty<DeskConfiguration> configurationProperty() {
        return configuration;
    }

    /** Returns the current configuration snapshot. */
    public DeskConfiguration configuration() {
        return configuration.get();
    }

    /** Selects a tabletop material. */
    public void selectMaterial(Material material) {
        configuration.set(configuration().withMaterial(Objects.requireNonNull(material)));
    }

    /** Selects a desk size. */
    public void selectSize(DeskSize size) {
        configuration.set(configuration().withSize(Objects.requireNonNull(size)));
    }

    /** Adds or removes an accessory selection. */
    public void selectAccessory(Accessory accessory, boolean selected) {
        configuration.set(configuration().withAccessory(accessory, selected));
    }

    /** Restores the default Oak Small configuration without accessories. */
    public void reset() {
        configuration.set(new DeskConfiguration());
    }
}
