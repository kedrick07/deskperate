package io.github.kedrick07.deskperate.ui;

import io.github.kedrick07.deskperate.config.AppConfig;
import io.github.kedrick07.deskperate.model.InstallmentQuote;
import io.github.kedrick07.deskperate.model.PaymentMethod;
import io.github.kedrick07.deskperate.model.PaymentRequest;
import io.github.kedrick07.deskperate.model.PaymentResult;
import io.github.kedrick07.deskperate.model.PaymentStatus;
import io.github.kedrick07.deskperate.service.CartService;
import io.github.kedrick07.deskperate.service.FinancingProvider;
import io.github.kedrick07.deskperate.service.MockPaymentGateway;
import io.github.kedrick07.deskperate.service.PaymentGateway;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Checkout demonstration with provider-neutral boundaries and mock-only outcomes. */
public final class CheckoutView extends BorderPane {

    private static final Logger LOGGER = Logger.getLogger(CheckoutView.class.getName());
    private final CartService cart;
    private final PaymentGateway paymentGateway;
    private final MockPaymentGateway mockGateway;
    private final FinancingProvider financingProvider;
    private final ComboBox<PaymentMethod> methods = new ComboBox<>();
    private final ComboBox<Integer> terms = new ComboBox<>();
    private final ComboBox<PaymentStatus> outcomes = new ComboBox<>();
    private final Label orderSummary = new Label();
    private final Label total = new Label();
    private final Label financingEstimate = new Label();
    private final Label result = new Label();
    private final Button payButton = new Button("Place Demo Order");

    public CheckoutView(
            CartService cart,
            PaymentGateway paymentGateway,
            MockPaymentGateway mockGateway,
            FinancingProvider financingProvider,
            AppConfig config,
            Runnable onBackToCart
    ) {
        this.cart = Objects.requireNonNull(cart, "cart must not be null");
        this.paymentGateway = Objects.requireNonNull(paymentGateway, "paymentGateway must not be null");
        this.mockGateway = Objects.requireNonNull(mockGateway, "mockGateway must not be null");
        this.financingProvider = Objects.requireNonNull(financingProvider, "financingProvider must not be null");
        Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(onBackToCart, "onBackToCart must not be null");
        getStyleClass().add("page-root");

        Button back = new Button("Back to Cart");
        back.getStyleClass().addAll("button", "secondary-button");
        back.setOnAction(event -> onBackToCart.run());
        Label title = new Label("Checkout");
        title.getStyleClass().add("page-title");
        HBox header = new HBox(18, back, title);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 28, 16, 28));
        setTop(header);

        VBox content = new VBox(18);
        content.setMaxWidth(780);
        content.setPadding(new Insets(24));
        content.getStyleClass().add("checkout-card");
        Label summaryTitle = styledLabel("Order Summary", "section-title");
        orderSummary.setWrapText(true);
        orderSummary.getStyleClass().add("summary-label");
        total.getStyleClass().add("summary-total-value");
        refreshCartSummary();
        content.getChildren().addAll(summaryTitle, orderSummary, total, new javafx.scene.control.Separator());

        methods.getItems().setAll(PaymentMethod.values());
        methods.getSelectionModel().selectFirst();
        methods.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().addAll(
                styledLabel("Payment method", "section-title"),
                methods,
                styledLabel("Simulation outcome", "section-title")
        );
        outcomes.getItems().setAll(PaymentStatus.values());
        outcomes.getSelectionModel().select(PaymentStatus.SUCCEEDED);
        outcomes.setMaxWidth(Double.MAX_VALUE);
        content.getChildren().add(outcomes);

        Label financingTitle = styledLabel("Financing estimate", "section-title");
        terms.getItems().setAll(3, 6, 12);
        terms.getSelectionModel().select(Integer.valueOf(6));
        terms.setMaxWidth(Double.MAX_VALUE);
        terms.setOnAction(event -> updateFinancingEstimate());
        financingEstimate.getStyleClass().add("summary-label");
        content.getChildren().addAll(
                financingTitle,
                new Label("Choose an example term (months):"),
                terms,
                financingEstimate
        );
        updateFinancingEstimate();

        Label demoNotice = new Label(config.paymentMode() == AppConfig.PaymentMode.SANDBOX
                ? "Sandbox mode selected; no provider is connected. This screen remains simulated."
                : "Demo only — no payment is sent and no money is taken.");
        demoNotice.getStyleClass().add("summary-muted");
        result.getStyleClass().add("payment-result");

        payButton.getStyleClass().addAll("button", "primary-button");
        payButton.setOnAction(event -> submitPayment());
        content.getChildren().addAll(demoNotice, payButton, result);
        cart.addChangeListener(ignored -> refreshCartSummary());

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.getStyleClass().add("page-scroll");
        scrollPane.setFitToWidth(true);
        setCenter(scrollPane);
    }

    private String buildOrderSummary() {
        if (cart.items().isEmpty()) {
            return "Your cart is empty.";
        }
        return cart.items().stream()
                .map(item -> {
                    String accessories = item.accessories().stream()
                            .map(accessory -> accessory.displayName())
                            .reduce((first, second) -> first + ", " + second)
                            .map(names -> " — " + names)
                            .orElse("");
                    return item.quantity() + " × " + item.size().displayName() + " "
                            + item.material().displayName() + " Desk" + accessories
                            + " — " + formatRm(item.linePriceRm());
                })
                .reduce((first, second) -> first + "\n" + second)
                .orElse("Your cart is empty.");
    }

    private void refreshCartSummary() {
        orderSummary.setText(buildOrderSummary());
        total.setText("Total: " + formatRm(cart.subtotalRm()));
        payButton.setDisable(cart.items().isEmpty());
        updateFinancingEstimate();
    }

    private void updateFinancingEstimate() {
        Integer term = terms.getValue();
        if (term == null) {
            financingEstimate.setText("");
            return;
        }
        InstallmentQuote quote = financingProvider.quote(cart.subtotalRm(), term);
        financingEstimate.setText(String.format(
                "Example: RM %s / month for %d months. %s",
                quote.monthlyPaymentRm().toPlainString(),
                quote.termMonths(),
                quote.disclaimer()
        ));
    }

    private void submitPayment() {
        if (cart.items().isEmpty()) {
            UiAlerts.showError("Cart is empty", "Add a desk configuration before checking out.");
            return;
        }
        PaymentStatus selectedOutcome = outcomes.getValue();
        PaymentMethod method = methods.getValue();
        if (selectedOutcome == null || method == null) {
            UiAlerts.showError("Checkout incomplete", "Select a payment method and simulation outcome.");
            return;
        }

        mockGateway.setNextStatus(selectedOutcome);
        PaymentRequest request = new PaymentRequest(UUID.randomUUID().toString(), cart.subtotalRm(), method);
        payButton.setDisable(true);
        result.setText("Simulating payment…");
        paymentGateway.submit(request).whenComplete((paymentResult, failure) ->
                Platform.runLater(() -> showPaymentResult(paymentResult, failure)));
    }

    private void showPaymentResult(PaymentResult paymentResult, Throwable failure) {
        payButton.setDisable(false);
        if (failure != null) {
            Throwable cause = failure instanceof CompletionException && failure.getCause() != null
                    ? failure.getCause()
                    : failure;
            LOGGER.log(Level.SEVERE, "Mock checkout failed unexpectedly", cause);
            result.setText("The demo payment could not be completed: " + cause.getMessage());
            return;
        }
        result.setText(paymentResult.message() + " Status: " + paymentResult.status());
        result.getStyleClass().removeAll("payment-succeeded", "payment-failed", "payment-pending");
        result.getStyleClass().add(switch (paymentResult.status()) {
            case SUCCEEDED -> "payment-succeeded";
            case FAILED -> "payment-failed";
            case PENDING -> "payment-pending";
        });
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
