package io.github.kedrick07.deskperate.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/** Accessible cart navigation button with a live item-count badge. */
public final class CartButton extends StackPane {

    private final Button button = new Button("Cart");
    private final Label badge = new Label("0");

    public CartButton(Runnable onOpenCart) {
        button.getStyleClass().addAll("button", "secondary-button", "cart-button");
        button.setOnAction(event -> onOpenCart.run());
        badge.getStyleClass().add("cart-badge");
        badge.setMinSize(22, 22);
        badge.setAlignment(Pos.CENTER);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        getChildren().addAll(button, badge);
        setCount(0);
    }

    /** Updates the displayed badge and the button's accessible name. */
    public void setCount(int count) {
        badge.setText(count > 99 ? "99+" : Integer.toString(count));
        badge.setVisible(count > 0);
        button.setAccessibleText(count == 1 ? "Cart, 1 item" : "Cart, " + count + " items");
    }
}
