package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class HomePage extends Application {

    private static final String BG_PATH = "assets/homepage_bg.png";

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Home Page");

        // Button to navigate to DeskperateGUI
        Button navigateButton = new Button("Customize Now");
        navigateButton.setStyle("-fx-font-size: 30px; -fx-background-color: #ffffff; -fx-text-fill: black;");
        navigateButton.setOnAction(e -> {
            DeskperateGUI deskperateGUI = new DeskperateGUI();
            try {
                deskperateGUI.start(primaryStage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // AnchorPane layout
        AnchorPane anchorPane = new AnchorPane();
        anchorPane.getChildren().add(navigateButton);

        // Position the button
        AnchorPane.setTopAnchor(navigateButton, 720.0);
        AnchorPane.setLeftAnchor(navigateButton, 110.0);

        // Background image
        Image bgImg = new Image(BG_PATH, 1920, 1080, false, true);
        BackgroundImage backgroundImage = new BackgroundImage(
                bgImg,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT,
                BackgroundSize.DEFAULT
        );
        anchorPane.setBackground(new Background(backgroundImage));

        // Scene setup
        Scene scene = new Scene(anchorPane, 1920, 1080);
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
