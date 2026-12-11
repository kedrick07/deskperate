package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.model.DeskConfiguration;
import io.github.kedrick07.deskperate.model.OrderLineItem;
import io.github.kedrick07.deskperate.service.PricingService;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Objects;

/** Displays current configuration pricing and actions. */
public final class OrderSummaryPane extends VBox {

    private final PricingService pricing;
    private final GridPane itemsGrid = new GridPane();
    private final Label totalValue = styledLabel("", "summary-total-value");

    public OrderSummaryPane(PricingService pricing, Runnable onAddToCart, Runnable onReset) {
        super(14);
        this.pricing = Objects.requireNonNull(pricing, "pricing must not be null");
        Objects.requireNonNull(onAddToCart, "onAddToCart must not be null");
        Objects.requireNonNull(onReset, "onReset must not be null");
        getStyleClass().add("summary-card");
        setMinWidth(300);
        setPrefWidth(350);

        Label heading = styledLabel("Order Summary", "summary-heading");
        configureTwoColumns(itemsGrid);

        GridPane totalRow = new GridPane();
        configureTwoColumns(totalRow);
        totalRow.add(styledLabel("Total", "summary-total-label"), 0, 0);
        totalRow.add(totalValue, 1, 0);

        Button addButton = new Button("ADD TO CART");
        addButton.getStyleClass().addAll("button", "primary-button");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.setOnAction(event -> onAddToCart.run());

        Button resetButton = new Button("Reset to Default");
        resetButton.getStyleClass().addAll("button", "secondary-button");
        resetButton.setMaxWidth(Double.MAX_VALUE);
        resetButton.setOnAction(event -> onReset.run());

        getChildren().addAll(
                heading,
                new Separator(),
                itemsGrid,
                new Separator(),
                totalRow,
                addButton,
                resetButton
        );
    }

    public void render(DeskConfiguration configuration) {
        itemsGrid.getChildren().clear();
        int row = 0;
        row = addRow(row, "Material: " + configuration.material().displayName(), "Included");
        for (OrderLineItem item : pricing.lineItems(configuration)) {
            row = addRow(row, item.label(), formatRm(item.priceRm()));
        }
        if (configuration.accessories().isEmpty()) {
            Label none = styledLabel("No accessories selected", "summary-muted");
            itemsGrid.add(none, 0, row, 2, 1);
        }
        totalValue.setText(formatRm(pricing.totalPriceRm(configuration)));
    }

    private int addRow(int row, String name, String price) {
        itemsGrid.add(styledLabel(name, "summary-label"), 0, row);
        itemsGrid.add(styledLabel(price, "summary-value"), 1, row);
        return row + 1;
    }

    private static void configureTwoColumns(GridPane grid) {
        grid.setHgap(12);
        grid.setVgap(8);
        ColumnConstraints name = new ColumnConstraints();
        name.setHgrow(Priority.ALWAYS);
        ColumnConstraints price = new ColumnConstraints();
        price.setHalignment(HPos.RIGHT);
        grid.getColumnConstraints().addAll(name, price);
    }

    private static Label styledLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private static String formatRm(int amount) {
        return String.format("RM %,d", amount);
    }
}
