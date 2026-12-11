package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.model.Accessory;
import io.github.kedrick07.deskperate.model.CartItem;
import io.github.kedrick07.deskperate.service.CartService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Persistent cart screen with thumbnails, quantities, and subtotal. */
public final class CartView extends BorderPane {

    private static final Logger LOGGER = Logger.getLogger(CartView.class.getName());
    private final CartService cart;
    private final Runnable onContinue;
    private final Runnable onCheckout;
    private final VBox rows = new VBox(12);
    private final Label subtotal = new Label();
    private final Button checkoutButton = new Button("Continue to Checkout");

    public CartView(CartService cart, Runnable onContinue, Runnable onCheckout) {
        this.cart = Objects.requireNonNull(cart, "cart must not be null");
        this.onContinue = Objects.requireNonNull(onContinue, "onContinue must not be null");
        this.onCheckout = Objects.requireNonNull(onCheckout, "onCheckout must not be null");
        getStyleClass().add("page-root");

        Button back = new Button("Continue customizing");
        back.getStyleClass().addAll("button", "secondary-button");
        back.setOnAction(event -> onContinue.run());
        Label title = new Label("Your Cart");
        title.getStyleClass().add("page-title");
        HBox header = new HBox(18, back, title);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 28, 16, 28));
        setTop(header);

        rows.getStyleClass().add("cart-rows");
        ScrollPane scrollPane = new ScrollPane(rows);
        scrollPane.getStyleClass().add("page-scroll");
        scrollPane.setFitToWidth(true);
        setCenter(scrollPane);

        Label subtotalTitle = new Label("Subtotal");
        subtotalTitle.getStyleClass().add("summary-total-label");
        subtotal.getStyleClass().add("summary-total-value");
        checkoutButton.getStyleClass().addAll("button", "primary-button");
        checkoutButton.setOnAction(event -> onCheckout.run());
        VBox footer = new VBox(12, subtotalTitle, subtotal, checkoutButton);
        footer.getStyleClass().add("cart-footer");
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(18, 28, 24, 28));
        setBottom(footer);

        cart.addChangeListener(ignored -> refresh());
        refresh();
    }

    private void refresh() {
        rows.getChildren().clear();
        if (cart.items().isEmpty()) {
            Label empty = new Label("Your cart is empty. Configure a desk to get started.");
            empty.getStyleClass().add("empty-state");
            rows.getChildren().add(empty);
        } else {
            for (CartItem item : cart.items()) {
                rows.getChildren().add(createRow(item));
            }
        }
        subtotal.setText(formatRm(cart.subtotalRm()));
        checkoutButton.setDisable(cart.items().isEmpty());
    }

    private HBox createRow(CartItem item) {
        StackPane thumbnail = createThumbnail(item);

        Label title = new Label(item.size().displayName() + " " + item.material().displayName() + " Desk");
        title.getStyleClass().add("cart-item-title");
        Label accessories = new Label(accessorySummary(item));
        accessories.getStyleClass().add("summary-muted");
        accessories.setWrapText(true);
        Label price = new Label(formatRm(item.linePriceRm()));
        price.getStyleClass().add("summary-value");

        Button decrement = new Button("−");
        decrement.getStyleClass().addAll("button", "quantity-button");
        decrement.setAccessibleText("Decrease quantity");
        decrement.setDisable(item.quantity() <= 1);
        decrement.setOnAction(event -> updateQuantity(item, item.quantity() - 1));
        Label quantity = new Label(Integer.toString(item.quantity()));
        quantity.getStyleClass().add("quantity-value");
        Button increment = new Button("+");
        increment.getStyleClass().addAll("button", "quantity-button");
        increment.setAccessibleText("Increase quantity");
        increment.setOnAction(event -> updateQuantity(item, item.quantity() + 1));

        Button remove = new Button("Remove");
        remove.getStyleClass().addAll("button", "secondary-button");
        remove.setOnAction(event -> removeItem(item));
        HBox controls = new HBox(8, decrement, quantity, increment, remove);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox details = new VBox(8, title, accessories, price, controls);
        details.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(details, Priority.ALWAYS);

        HBox row = new HBox(18, thumbnail, details);
        row.getStyleClass().add("cart-item-card");
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private StackPane createThumbnail(CartItem item) {
        StackPane frame = new StackPane();
        frame.getStyleClass().add("cart-thumbnail");
        frame.setMinSize(176, 99);
        frame.setPrefSize(176, 99);
        try {
            Image image = loadSnapshot(item);
            ImageView thumbnail = new ImageView(image);
            thumbnail.setFitWidth(176);
            thumbnail.setFitHeight(99);
            thumbnail.setPreserveRatio(true);
            frame.getChildren().add(thumbnail);
        } catch (IllegalStateException exception) {
            LOGGER.log(Level.WARNING, "Unable to display cart preview for item " + item.id(), exception);
            Label unavailable = new Label("Preview unavailable");
            unavailable.getStyleClass().add("summary-muted");
            frame.getChildren().add(unavailable);
        }
        return frame;
    }

    private Image loadSnapshot(CartItem item) {
        Path path = cart.snapshotPath(item.snapshotFileName());
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Cart preview image is missing: " + path.getFileName());
        }
        Image image = new Image(path.toUri().toString(), 352, 198, true, true);
        if (image.isError()) {
            throw new IllegalStateException("Could not read cart preview image: " + path.getFileName(), image.getException());
        }
        return image;
    }

    private void updateQuantity(CartItem item, int quantity) {
        try {
            cart.setQuantity(item.id(), quantity);
        } catch (IOException | IllegalArgumentException exception) {
            showCartError(exception);
        }
    }

    private void removeItem(CartItem item) {
        try {
            cart.remove(item.id());
        } catch (IOException | IllegalArgumentException exception) {
            showCartError(exception);
        }
    }

    private static String accessorySummary(CartItem item) {
        if (item.accessories().isEmpty()) {
            return "No accessories";
        }
        return item.accessories().stream()
                .map(Accessory::displayName)
                .reduce((first, second) -> first + ", " + second)
                .orElse("No accessories");
    }

    private void showCartError(Exception exception) {
        LOGGER.log(Level.SEVERE, "Unable to update the cart", exception);
        UiAlerts.showError("Cart update failed", exception.getMessage());
    }

    private static String formatRm(int amount) {
        return String.format("RM %,d", amount);
    }
}
