package io.github.kedrick07.deskperate;

import io.github.kedrick07.deskperate.app.ApplicationState;
import io.github.kedrick07.deskperate.navigation.SceneManager;
import io.github.kedrick07.deskperate.resource.ResourceLoader;
import io.github.kedrick07.deskperate.ui.CartView;
import io.github.kedrick07.deskperate.ui.CheckoutView;
import io.github.kedrick07.deskperate.ui.ConfiguratorView;
import io.github.kedrick07.deskperate.ui.HomeView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JavaFX application entry point and composition root. */
public final class DeskperateApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(DeskperateApp.class.getName());
    private ApplicationState state;
    private SceneManager navigator;
    private HomeView homeView;
    private ConfiguratorView configuratorView;
    private CartView cartView;
    private CheckoutView checkoutView;

    @Override
    public void start(Stage primaryStage) {
        try {
            state = new ApplicationState();
        } catch (IOException | RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Unable to initialize Deskperate application state", exception);
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Deskperate could not start");
            alert.setHeaderText("Application data could not be loaded");
            alert.setContentText(exception.getMessage());
            alert.showAndWait();
            throw new IllegalStateException("Deskperate startup failed", exception);
        }

        Scene scene = new Scene(new StackPane(), 1280, 800);
        URL stylesheet = getClass().getResource("/styles/app.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Stylesheet not found on classpath: /styles/app.css");
        }
        scene.getStylesheets().add(stylesheet.toExternalForm());
        navigator = new SceneManager(primaryStage, scene);
        ResourceLoader resources = new ResourceLoader();

        homeView = new HomeView(resources, this::showConfigurator);
        configuratorView = new ConfiguratorView(
                state.configurator(),
                resources,
                state.pricing(),
                state.cart(),
                this::showHome,
                this::showCart
        );
        cartView = new CartView(state.cart(), this::showConfigurator, this::showCheckout);
        checkoutView = new CheckoutView(
                state.cart(),
                state.paymentGateway(),
                state.paymentGateway(),
                state.financingProvider(),
                state.config(),
                this::showCart
        );

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(840);
        primaryStage.setMinHeight(620);
        primaryStage.setTitle("Deskperate");
        primaryStage.setMaximized(true);
        showHome();
        primaryStage.show();
    }

    private void showHome() {
        navigator.show(homeView, "Deskperate — Home");
    }

    private void showConfigurator() {
        navigator.show(configuratorView, "Deskperate — Configure your desk");
    }

    private void showCart() {
        navigator.show(cartView, "Deskperate — Cart");
    }

    private void showCheckout() {
        navigator.show(checkoutView, "Deskperate — Checkout demo");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
