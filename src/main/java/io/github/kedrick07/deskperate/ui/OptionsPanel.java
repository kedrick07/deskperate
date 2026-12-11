package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.DeskSize;
import io.github.kedrick07.deskperate.model.Material;
import io.github.kedrick07.deskperate.resource.ResourceLoader;
import io.github.kedrick07.deskperate.viewmodel.ConfiguratorViewModel;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** JavaFX controls for material, size, and accessory selection. */
public final class OptionsPanel extends VBox {

    private static final Rectangle2D MATERIAL_CROP = new Rectangle2D(560, 490, 795, 520);
    private static final Rectangle2D ACCESSORY_CROP = new Rectangle2D(585, 165, 750, 750);

    private final ConfiguratorViewModel viewModel;
    private final Map<Material, ToggleButton> materialButtons = new EnumMap<>(Material.class);
    private final Map<DeskSize, ToggleButton> sizeButtons = new EnumMap<>(DeskSize.class);
    private final Map<Accessory, ToggleButton> accessoryButtons = new EnumMap<>(Accessory.class);

    public OptionsPanel(ConfiguratorViewModel viewModel, ResourceLoader resources) {
        super(14);
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel must not be null");
        Objects.requireNonNull(resources, "resources must not be null");
        getStyleClass().add("options-panel");
        setFillWidth(true);

        HBox materialAndSize = new HBox(14, buildMaterialSection(resources), buildSizeSection());
        materialAndSize.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(materialAndSize.getChildren().get(1), Priority.ALWAYS);

        getChildren().addAll(materialAndSize, buildAccessoriesSection(resources));
        syncFrom(viewModel.configuration());
    }

    public void syncFrom(DeskConfiguration configuration) {
        ToggleButton material = materialButtons.get(configuration.material());
        if (material != null) {
            material.setSelected(true);
        }
        ToggleButton size = sizeButtons.get(configuration.size());
        if (size != null) {
            size.setSelected(true);
        }
        accessoryButtons.forEach((accessory, button) ->
                button.setSelected(configuration.accessories().contains(accessory)));
    }

    private VBox buildMaterialSection(ResourceLoader resources) {
        VBox section = createSectionCard("Material");
        HBox choices = new HBox(8);
        ToggleGroup group = new ToggleGroup();
        for (Material material : Material.values()) {
            ImageView image = croppedIcon(resources.materialThumbnail(material), MATERIAL_CROP, 72, 48);
            Label label = styledLabel(material.displayName(), "option-title");
            VBox content = new VBox(4, image, label);
            content.setAlignment(Pos.CENTER);
            ToggleButton button = cardToggle(content, "material-toggle");
            button.setToggleGroup(group);
            button.setOnAction(event -> viewModel.selectMaterial(material));
            materialButtons.put(material, button);
            choices.getChildren().add(button);
        }
        section.getChildren().add(choices);
        HBox.setHgrow(section, Priority.NEVER);
        return section;
    }

    private VBox buildSizeSection() {
        VBox section = createSectionCard("Size");
        HBox choices = new HBox(8);
        ToggleGroup group = new ToggleGroup();
        for (DeskSize size : DeskSize.values()) {
            Label name = styledLabel(size.displayName(), "size-title");
            Label price = styledLabel(String.format("RM %,d", size.priceRm()), "option-price");
            VBox content = new VBox(5, name, price);
            content.setAlignment(Pos.CENTER);
            ToggleButton button = cardToggle(content, "size-toggle");
            button.setToggleGroup(group);
            button.setOnAction(event -> viewModel.selectSize(size));
            sizeButtons.put(size, button);
            choices.getChildren().add(button);
            HBox.setHgrow(button, Priority.ALWAYS);
        }
        section.getChildren().add(choices);
        HBox.setHgrow(section, Priority.ALWAYS);
        return section;
    }

    private VBox buildAccessoriesSection(ResourceLoader resources) {
        VBox section = createSectionCard("Accessories");
        TilePane choices = new TilePane(8, 8);
        choices.setPrefColumns(3);
        choices.setTileAlignment(Pos.CENTER);
        for (Accessory accessory : Accessory.values()) {
            ImageView image = croppedIcon(resources.accessoryThumbnail(accessory), ACCESSORY_CROP, 50, 50);
            Label name = styledLabel(accessory.displayName(), "option-title");
            name.setWrapText(true);
            name.setTextAlignment(TextAlignment.CENTER);
            name.setAlignment(Pos.CENTER);
            name.setPrefHeight(34);
            Label price = styledLabel("+RM " + accessory.priceRm(), "option-price");
            VBox content = new VBox(4, image, name, price);
            content.setAlignment(Pos.CENTER);
            ToggleButton button = cardToggle(content, "accessory-toggle");
            button.setOnAction(event ->
                    viewModel.selectAccessory(accessory, button.isSelected()));
            accessoryButtons.put(accessory, button);
            choices.getChildren().add(button);
        }
        section.getChildren().add(choices);
        return section;
    }

    private static VBox createSectionCard(String headingText) {
        VBox section = new VBox(10);
        section.getStyleClass().add("section-card");
        Label heading = styledLabel(headingText, "section-title");
        section.getChildren().add(heading);
        return section;
    }

    private static ToggleButton cardToggle(VBox content, String variantClass) {
        ToggleButton button = new ToggleButton();
        button.setGraphic(content);
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.getStyleClass().addAll("option-toggle", variantClass);
        return button;
    }

    private static ImageView croppedIcon(Image image, Rectangle2D crop, double width, double height) {
        ImageView view = new ImageView(image);
        view.setViewport(crop);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }

    private static Label styledLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }
}
