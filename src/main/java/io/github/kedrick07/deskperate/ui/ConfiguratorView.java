package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.resource.ResourceLoader;
import io.github.kedrick07.deskperate.service.CartService;
import io.github.kedrick07.deskperate.service.PricingService;
import io.github.kedrick07.deskperate.viewmodel.ConfiguratorViewModel;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Responsive configurator page backed by a view model and shared cart service. */
public final class ConfiguratorView extends BorderPane {

    private static final Logger LOGGER = Logger.getLogger(ConfiguratorView.class.getName());
    private final ConfiguratorViewModel viewModel;
    private final ResourceLoader resources;
    private final DeskPreviewPane previewPane;
    private final OptionsPanel optionsPanel;
    private final OrderSummaryPane summaryPane;
    private final VBox leftColumn;
    private final CartService cartService;
    private final Runnable onOpenCart;

    public ConfiguratorView(
            ConfiguratorViewModel viewModel,
            ResourceLoader resources,
            PricingService pricing,
            CartService cart,
            Runnable onNavigateHome,
            Runnable onOpenCart
    ) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel must not be null");
        this.resources = Objects.requireNonNull(resources, "resources must not be null");
        Objects.requireNonNull(pricing, "pricing must not be null");
        Objects.requireNonNull(cart, "cart must not be null");
        Objects.requireNonNull(onNavigateHome, "onNavigateHome must not be null");
        Objects.requireNonNull(onOpenCart, "onOpenCart must not be null");
        this.cartService = cart;
        this.onOpenCart = onOpenCart;

        getStyleClass().add("configurator-root");
        BackgroundSize backgroundSize = new BackgroundSize(1, 1, true, true, false, false);
        setBackground(new Background(new BackgroundImage(
                resources.configuratorBackground(),
                BackgroundRepeat.REPEAT,
                BackgroundRepeat.REPEAT,
                BackgroundPosition.DEFAULT,
                backgroundSize
        )));

        previewPane = new DeskPreviewPane(resources);
        optionsPanel = new OptionsPanel(viewModel, resources);
        summaryPane = new OrderSummaryPane(
                pricing,
                this::addCurrentBuildToCart,
                viewModel::reset
        );
        leftColumn = new VBox(14, previewPane, optionsPanel);
        leftColumn.setAlignment(Pos.TOP_CENTER);
        leftColumn.setMinWidth(320);

        setTop(buildHeader(resources, cart, onNavigateHome, onOpenCart));
        setCenter(buildWorkspace());
        viewModel.configurationProperty().addListener((observable, oldValue, newValue) -> refresh(newValue));
        refresh(viewModel.configuration());
    }

    private HBox buildHeader(
            ResourceLoader resources,
            CartService cart,
            Runnable onNavigateHome,
            Runnable onOpenCart
    ) {
        ImageView logoImage = new ImageView(resources.logo());
        logoImage.setFitHeight(34);
        logoImage.setPreserveRatio(true);
        Button logo = new Button();
        logo.setGraphic(logoImage);
        logo.setAccessibleText("Deskperate home");
        logo.getStyleClass().addAll("button", "logo-button");
        logo.setOnAction(event -> onNavigateHome.run());

        HBox left = new HBox(logo);
        left.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(left, Priority.ALWAYS);

        CartButton cartButton = new CartButton(onOpenCart);
        cartButton.setCount(cart.itemCount());
        cart.addChangeListener(service -> cartButton.setCount(service.itemCount()));

        HBox header = new HBox(20, left, cartButton);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12, 26, 12, 26));
        return header;
    }

    private ScrollPane buildWorkspace() {
        FlowPane workspace = new FlowPane();
        workspace.setHgap(22);
        workspace.setVgap(22);
        workspace.setAlignment(Pos.TOP_CENTER);
        workspace.setPadding(new Insets(14, 24, 28, 24));

        VBox rightColumn = new VBox(summaryPane);
        rightColumn.setAlignment(Pos.TOP_CENTER);
        rightColumn.setMinWidth(300);

        workspace.getChildren().addAll(leftColumn, rightColumn);
        ScrollPane scrollPane = new ScrollPane(workspace);
        scrollPane.getStyleClass().add("configurator-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.viewportBoundsProperty().addListener((observable, oldBounds, newBounds) ->
                resizeWorkspace(workspace, newBounds));
        return scrollPane;
    }

    private void resizeWorkspace(FlowPane workspace, Bounds viewport) {
        double width = Math.max(320, Math.min(900, viewport.getWidth() - 48));
        leftColumn.setPrefWidth(width);
        previewPane.setPrefWidth(width);
        optionsPanel.setPrefWidth(width);
        workspace.setPrefWrapLength(Math.max(320, viewport.getWidth() - 24));
    }

    private void refresh(DeskConfiguration configuration) {
        previewPane.render(configuration, resources);
        summaryPane.render(configuration);
        optionsPanel.syncFrom(configuration);
    }

    private void addCurrentBuildToCart() {
        try {
            cartService.add(viewModel.configuration(), previewPane.snapshotPng());
            onOpenCart.run();
        } catch (IOException | IllegalStateException exception) {
            LOGGER.log(Level.SEVERE, "Unable to add the current configuration to the cart", exception);
            UiAlerts.showError("Could not add to cart", exception.getMessage());
        }
    }
}
