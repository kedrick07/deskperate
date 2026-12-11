package io.github.kedrick07.deskperate.navigation;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/** Navigates one JavaFX scene between the application's root views. */
public final class SceneManager {

    private final Stage stage;
    private final Scene scene;

    /** Creates a navigator for the application's single stage and scene. */
    public SceneManager(Stage stage, Scene scene) {
        this.stage = Objects.requireNonNull(stage, "stage must not be null");
        this.scene = Objects.requireNonNull(scene, "scene must not be null");
    }

    /** Replaces the scene root and updates the stage title. */
    public void show(Parent view, String title) {
        scene.setRoot(Objects.requireNonNull(view, "view must not be null"));
        stage.setTitle(title);
    }
}
