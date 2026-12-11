package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.resource.ResourceLoader;
import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/** Landing page with real JavaFX text and controls over the cleaned artwork. */
public final class HomeView extends StackPane {

    private static final double DESIGN_WIDTH = 1195;
    private static final double DESIGN_HEIGHT = 673;

    public HomeView(ResourceLoader resources, Runnable onCustomize) {
        Objects.requireNonNull(resources, "resources must not be null");
        Objects.requireNonNull(onCustomize, "onCustomize must not be null");
        getStyleClass().add("home-root");

        Pane design = new Pane();
        design.setPrefSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        design.setMinSize(DESIGN_WIDTH, DESIGN_HEIGHT);
        design.setMaxSize(DESIGN_WIDTH, DESIGN_HEIGHT);

        ImageView background = new ImageView(resources.homeBackground());
        background.setFitWidth(DESIGN_WIDTH);
        background.setFitHeight(DESIGN_HEIGHT);
        background.setSmooth(true);

        ImageView logo = new ImageView(resources.logo());
        logo.setFitHeight(34);
        logo.setPreserveRatio(true);
        logo.setLayoutX(18);
        logo.setLayoutY(12);
        logo.setAccessibleText("Deskperate");

        Label heading = new Label("DESKPERATE");
        heading.getStyleClass().add("hero-heading");
        heading.setLayoutX(68);
        heading.setLayoutY(147);

        Label description = new Label(
                "Transform your workspace into a masterpiece of functionality and style. "
                        + "At Deskperate, we empower remote workers and creatives to design "
                        + "the perfect desk tailored to their unique needs."
        );
        description.getStyleClass().add("hero-copy");
        description.setWrapText(true);
        description.setMaxWidth(545);
        description.setLayoutX(68);
        description.setLayoutY(286);

        Label instruction = new Label("Click below to bring your dream desk to life.");
        instruction.getStyleClass().add("hero-copy");
        instruction.setLayoutX(68);
        instruction.setLayoutY(414);

        Button customize = new Button("Customize Now");
        customize.getStyleClass().addAll("button", "primary-button", "hero-button");
        customize.setOnAction(event -> onCustomize.run());
        customize.setLayoutX(68);
        customize.setLayoutY(460);

        design.getChildren().addAll(background, logo, heading, description, instruction, customize);

        Group scaledDesign = new Group(design);
        var scale = Bindings.min(widthProperty().divide(DESIGN_WIDTH), heightProperty().divide(DESIGN_HEIGHT));
        scaledDesign.scaleXProperty().bind(scale);
        scaledDesign.scaleYProperty().bind(scale);
        setAlignment(scaledDesign, Pos.CENTER);
        getChildren().add(scaledDesign);
    }
}
