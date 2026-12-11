package application;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.scene.Node;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javafx.scene.text.Font;

public class DeskperateGUI extends Application {

    // --- Style constants (consolidated duplicate CSS) ---
    private static final String MATERIAL_SELECTED_STYLE =
            "-fx-border-color: #000000; -fx-border-width: 1px; -fx-border-radius: 2px; -fx-background-color: black;";
    private static final String ACCESSORY_SELECTED_STYLE =
            "-fx-border-color: #000000; -fx-border-width: 1px; -fx-border-radius: 2px; -fx-background-color: black;";
    private static final String STYLE_TRANSPARENT = "-fx-background-color: transparent;";

    // --- UI state ---
    private final ToggleGroup materialGroup = new ToggleGroup();
    private final ToggleGroup sizeGroup = new ToggleGroup();
    private final Label summaryArea = new Label();
    private final Set<String> selectedAccessories = new HashSet<>();
    private final Map<String, Image> deskImages = new HashMap<>();
    private final Map<String, Map<String, Image>> accessoryImages = new HashMap<>();
    private final ImageView deskImageView = new ImageView();
    private final Map<String, ImageView> accessoryImageViews = new HashMap<>();
    private FlowPane accessoriesPane;  // kept as field so highlight methods can update actual UI
    private String selectedMaterial;
    private String selectedSize;

    public static void main(String[] args) {
        launch(args);
    }

    // --- Safe image loader (prevents silent null Image failures) ---
    private Image safeLoadImage(String path) {
        try {
            Image img = new Image(path);
            if (img.isError() || img.getException() != null) {
                System.err.println("Failed to load image: " + path);
                return null;
            }
            return img;
        } catch (Exception e) {
            System.err.println("Exception loading image: " + path + " -> " + e.getMessage());
            return null;
        }
    }

    private void loadAccessoryImages() {
        String[] accessories = {
            "Headphone Hook", "Dual Monitor Arm", "Single Monitor Arm",
            "Cup Holder", "Cable Tray", "PC Mount", "Monitor Arms Combined"
        };

        for (String accessory : accessories) {
            Map<String, Image> sizeImages = new HashMap<>();

            if (accessory.equals("Cup Holder")) {
                // Cup Holder has material-specific images per size
                sizeImages.put("Small_Oak", safeLoadImage("assets/small/cup_holder_oak.png"));
                sizeImages.put("Medium_Oak", safeLoadImage("assets/medium/cup_holder_oak.png"));
                sizeImages.put("Large_Oak", safeLoadImage("assets/large/cup_holder_oak.png"));
                sizeImages.put("Small_Walnut", safeLoadImage("assets/small/cup_holder_walnut.png"));
                sizeImages.put("Medium_Walnut", safeLoadImage("assets/medium/cup_holder_walnut.png"));
                sizeImages.put("Large_Walnut", safeLoadImage("assets/large/cup_holder_walnut.png"));
            } else if (accessory.equals("Monitor Arms Combined")) {
                // Combined monitor arms image per size
                sizeImages.put("Small", safeLoadImage("assets/small/triple_arm.png"));
                sizeImages.put("Medium", safeLoadImage("assets/medium/triple_arm.png"));
                sizeImages.put("Large", safeLoadImage("assets/large/triple_arm.png"));
            } else {
                // General case: one image per size
                String fileName = accessory.replace(" ", "_").toLowerCase() + ".png";
                sizeImages.put("Small", safeLoadImage("assets/small/" + fileName));
                sizeImages.put("Medium", safeLoadImage("assets/medium/" + fileName));
                sizeImages.put("Large", safeLoadImage("assets/large/" + fileName));
            }

            accessoryImages.put(accessory, sizeImages);

            // Initialize ImageView for each accessory
            ImageView accessoryView = new ImageView();
            accessoryView.setPreserveRatio(false);
            accessoryView.setFitWidth(1100);
            accessoryView.setFitHeight(619);
            accessoryView.setVisible(false);
            accessoryImageViews.put(accessory, accessoryView);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Combined Desk Customization App");

        // Load desk and accessory images
        loadDeskImages();
        loadAccessoryImages();

        // Header
        HBox header = createHeader();

        // Pane for image insertion
        StackPane imageInsertionPane = new StackPane();
        imageInsertionPane.setStyle("-fx-background-color: transparent;");

        // Background image
        ImageView backgroundImageView = new ImageView(safeLoadImage("assets/background.png"));
        backgroundImageView.setPreserveRatio(false);
        backgroundImageView.setFitWidth(1100);
        backgroundImageView.setFitHeight(619);
        imageInsertionPane.getChildren().add(backgroundImageView);

        // Desk image
        deskImageView.setPreserveRatio(false);
        deskImageView.setFitWidth(1100);
        deskImageView.setFitHeight(619);
        imageInsertionPane.getChildren().add(deskImageView);

        // Accessory images
        accessoryImageViews.values().forEach(imageInsertionPane.getChildren()::add);

        // Material and Size section
        HBox materialAndSizeSection = new HBox(20);
        materialAndSizeSection.setStyle("-fx-border-color: black; -fx-border-width: 1px;");
        materialAndSizeSection.getChildren().addAll(createMaterialSelection(), createSizeSelection());
        materialAndSizeSection.setAlignment(Pos.CENTER);

        // Left section
        VBox leftSection = new VBox(10);
        leftSection.getChildren().addAll(
                imageInsertionPane,
                materialAndSizeSection,
                createAccessoriesSelection()
        );

        // Right section
        VBox rightSection = new VBox(10);
        VBox summaryBox = createSummaryDisplay();

        Button addToCartButton = new Button("ADD TO CART");
        addToCartButton.setStyle("-fx-font-size: 16px; -fx-background-color: #007ACC; -fx-text-fill: white;");
        addToCartButton.setOnAction(e -> showCartConfirmation());

        rightSection.getChildren().addAll(summaryBox, addToCartButton);
        rightSection.setAlignment(Pos.TOP_CENTER);

        // Main container
        HBox mainContainer = new HBox(20);
        mainContainer.getChildren().addAll(leftSection, rightSection);

        // Layout
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(mainContainer);

        // Set a background for the entire scene (behind all elements)
        String backgroundImagePath = "assets/gui_bg.png";
        Image bgImg = safeLoadImage(backgroundImagePath);
        BackgroundImage backgroundImage = new BackgroundImage(
                bgImg != null ? bgImg : new Image("assets/background.png"),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.DEFAULT,
                BackgroundSize.DEFAULT
        );
        root.setBackground(new Background(backgroundImage));

        // Scene setup
        Scene scene = new Scene(root, 1920, 1080);
        primaryStage.setScene(scene);

        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(10));

        // Logo Button
        Button logoButton = new Button();
        ImageView logoImage = new ImageView(safeLoadImage("assets/deskperate_logo.png"));
        logoImage.setFitWidth(340);
        logoImage.setFitHeight(67);
        logoButton.setGraphic(logoImage);
        logoButton.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        logoButton.setOnAction(e -> {
            HomePage homePage = new HomePage();
            Stage stage = (Stage) logoButton.getScene().getWindow();
            try {
                homePage.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        header.getChildren().add(logoButton);
        return header;
    }

    private VBox createMaterialSelection() {
        VBox materialBox = new VBox(10);
        materialBox.setPadding(new Insets(10));
        Label materialLabel = new Label("Material:");
        HBox materialButtons = new HBox(10);

        ToggleButton oakButton = createMaterialButton("Oak", "assets/display/oak.png");
        ToggleButton walnutButton = createMaterialButton("Walnut", "assets/display/walnut.png");

        materialButtons.getChildren().addAll(oakButton, walnutButton);
        materialBox.getChildren().addAll(materialLabel, materialButtons);

        return materialBox;
    }

    /**
     * Creates a material toggle button (Oak / Walnut).
     * Only material buttons update selectedMaterial.
     */
    private ToggleButton createMaterialButton(String material, String imagePath) {
        ToggleButton button = new ToggleButton();
        button.setStyle(STYLE_TRANSPARENT);
        ImageView imageView = new ImageView(safeLoadImage(imagePath));
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        button.setGraphic(imageView);
        button.setToggleGroup(materialGroup);

        button.setOnAction(e -> {
            selectedMaterial = material;
            updateDeskPreview();

            // Highlight the selected material
            materialGroup.getToggles().forEach(toggle -> {
                ToggleButton tb = (ToggleButton) toggle;
                tb.setStyle(STYLE_TRANSPARENT);
            });

            button.setStyle(MATERIAL_SELECTED_STYLE);

            // Re-apply accessory highlights after material change
            preserveAccessoryButtonHighlights();
        });

        return button;
    }

    /**
     * Creates an accessory toggle button.
     * Accessory buttons do NOT modify selectedMaterial — they only toggle selectedAccessories.
     */
    private ToggleButton createAccessoryButton(String accessory, String imagePath) {
        ToggleButton button = new ToggleButton();
        button.setStyle(STYLE_TRANSPARENT);
        ImageView imageView = new ImageView(safeLoadImage(imagePath));
        imageView.setFitWidth(100);
        imageView.setFitHeight(100);
        button.setGraphic(imageView);
        button.setToggleGroup(null); // accessories are independent toggles, not mutually exclusive

        button.setOnAction(e -> {
            if (button.isSelected()) {
                selectedAccessories.add(accessory);
                button.setStyle(ACCESSORY_SELECTED_STYLE);
            } else {
                selectedAccessories.remove(accessory);
                button.setStyle(STYLE_TRANSPARENT);
                ImageView av = accessoryImageViews.get(accessory);
                if (av != null) av.setVisible(false);
            }
            updateDeskPreview();
        });

        return button;
    }

    private VBox createSizeSelection() {
        VBox sizeBox = new VBox(10);
        sizeBox.setPadding(new Insets(10));

        Label sizeLabel = new Label("Size:");
        HBox sizeButtons = new HBox(10);

        for (String size : new String[]{"Small", "Medium", "Large"}) {
            ToggleButton sizeButton = new ToggleButton(size);
            sizeButton.setToggleGroup(sizeGroup);
            sizeButton.setStyle("-fx-pref-width: 150px; -fx-pref-height: 50px; -fx-font-size: 16px;");

            sizeButton.setOnAction(e -> {
                selectedSize = size;
                updateDeskPreview();
            });
            sizeButtons.getChildren().add(sizeButton);
        }

        sizeBox.getChildren().addAll(sizeLabel, sizeButtons);
        return sizeBox;
    }

    private FlowPane createAccessoriesSelection() {
        accessoriesPane = new FlowPane(10, 0);
        accessoriesPane.setAlignment(Pos.CENTER);

        Map<String, String> accessoryButtonImages = Map.of(
                "Headphone Hook", "assets/display/headphone_holder.png",
                "Dual Monitor Arm", "assets/display/dual_arm.png",
                "Single Monitor Arm", "assets/display/single_arm.png",
                "Cup Holder", "assets/display/cup_holder.png",
                "Cable Tray", "assets/display/cable_manager.png",
                "PC Mount", "assets/display/pc_holder.png"
        );

        accessoryButtonImages.forEach((accessory, imagePath) -> {
            ToggleButton accessoryButton = createAccessoryButton(accessory, imagePath);

            // Restore highlight if accessory was previously selected
            if (selectedAccessories.contains(accessory)) {
                accessoryButton.setStyle(ACCESSORY_SELECTED_STYLE);
            }

            accessoriesPane.getChildren().add(accessoryButton);
        });

        return accessoriesPane;
    }

    private void loadDeskImages() {
        deskImages.put("Oak_Small", safeLoadImage("assets/small/oak.png"));
        deskImages.put("Oak_Medium", safeLoadImage("assets/medium/oak.png"));
        deskImages.put("Oak_Large", safeLoadImage("assets/large/oak.png"));
        deskImages.put("Walnut_Small", safeLoadImage("assets/small/walnut.png"));
        deskImages.put("Walnut_Medium", safeLoadImage("assets/medium/walnut.png"));
        deskImages.put("Walnut_Large", safeLoadImage("assets/large/walnut.png"));
    }

    private void updateDeskPreview() {
        // Update desk image based on selected material and size
        if (selectedMaterial != null && selectedSize != null) {
            String deskKey = selectedMaterial + "_" + selectedSize;
            Image deskImg = deskImages.get(deskKey);
            if (deskImg != null) {
                deskImageView.setImage(deskImg);
            }
        }

        // Manage accessory visibility
        boolean singleMonitorArmSelected = selectedAccessories.contains("Single Monitor Arm");
        boolean dualMonitorArmSelected = selectedAccessories.contains("Dual Monitor Arm");

        for (String accessory : accessoryImageViews.keySet()) {
            ImageView accessoryView = accessoryImageViews.get(accessory);

            // Handle combined monitor arms logic
            if (singleMonitorArmSelected && dualMonitorArmSelected && accessory.equals("Monitor Arms Combined")) {
                accessoryImageViews.get("Single Monitor Arm").setVisible(false);
                accessoryImageViews.get("Dual Monitor Arm").setVisible(false);

                String combinedKey = selectedSize != null ? selectedSize : "Small";
                Image combinedImg = accessoryImages.get("Monitor Arms Combined").get(combinedKey);
                if (combinedImg != null) {
                    accessoryView.setImage(combinedImg);
                    accessoryView.setVisible(true);
                }
            } else if (selectedAccessories.contains(accessory)) {
                String imageKey = selectedSize != null ? selectedSize : "Small";

                if (accessory.equals("Cup Holder")) {
                    // Cup Holder uses material-specific images
                    String materialSuffix = (selectedMaterial != null && selectedMaterial.equals("Oak")) ? "Oak" : "Walnut";
                    imageKey = imageKey + "_" + materialSuffix;
                }

                Image accessoryImg = accessoryImages.get(accessory).get(imageKey);
                if (accessoryImg != null) {
                    accessoryView.setImage(accessoryImg);
                    accessoryView.setVisible(true);
                }
            } else {
                accessoryView.setVisible(false);
            }
        }
        updateSummary();
    }

    /**
     * Re-applies highlight styling to already-selected accessory buttons
     * on the live accessories pane (not a throwaway copy).
     */
    private void preserveAccessoryButtonHighlights() {
        if (accessoriesPane == null) return;
        for (Node node : accessoriesPane.getChildren()) {
            if (node instanceof ToggleButton) {
                ToggleButton tb = (ToggleButton) node;
                if (selectedAccessories.contains(tb.getText())) {
                    tb.setStyle(ACCESSORY_SELECTED_STYLE);
                } else {
                    tb.setStyle(STYLE_TRANSPARENT);
                }
            }
        }
    }

    private VBox createSummaryDisplay() {
        VBox summaryBox = new VBox(10);
        summaryBox.setPadding(new Insets(10));
        summaryBox.setStyle("-fx-border-color: black; -fx-border-width: 1px;");

        Label titleLabel = new Label("ORDER SUMMARY\n\n");
        titleLabel.setFont(Font.font("ARIAL BLACK", 70));
        titleLabel.setStyle("-fx-font-weight: bold;");

        summaryBox.getChildren().addAll(titleLabel, summaryArea);
        return summaryBox;
    }

    private void updateSummary() {
        StringBuilder summaryContent = new StringBuilder();
        int totalPrice = 0;

        // Material info
        if (selectedMaterial != null) {
            summaryContent.append("Material: ").append(selectedMaterial).append("\n");
        } else {
            summaryContent.append("Material: None\n");
        }

        // Size info + price
        if (selectedSize != null) {
            summaryContent.append("Size: ").append(selectedSize);
            switch (selectedSize.toLowerCase()) {
                case "small":
                    summaryContent.append("\t\t\t\tRM 1200\n");
                    totalPrice += 1200;
                    break;
                case "medium":
                    summaryContent.append("\t\t\t\tRM 1500\n");
                    totalPrice += 1500;
                    break;
                case "large":
                    summaryContent.append("\t\t\t\tRM 1800\n");
                    totalPrice += 1800;
                    break;
                default:
                    summaryContent.append(" (None)\n");
            }
        } else {
            summaryContent.append("Size: None\n");
        }

        // Accessories info + prices
        summaryContent.append("\nAccessories:\n");
        if (selectedAccessories.isEmpty()) {
            summaryContent.append("None\n");
        } else {
            for (String accessory : selectedAccessories) {
                switch (accessory) {
                    case "Headphone Hook":
                        summaryContent.append("- ").append(accessory).append("\t\t\tRM 50\n");
                        totalPrice += 50;
                        break;
                    case "Dual Monitor Arm":
                        summaryContent.append("- ").append(accessory).append("\t\t\tRM 250\n");
                        totalPrice += 250;
                        break;
                    case "Single Monitor Arm":
                        summaryContent.append("- ").append(accessory).append("\t\t\tRM 150\n");
                        totalPrice += 150;
                        break;
                    case "Cable Tray":
                        summaryContent.append("- ").append(accessory).append("\t\t\t\tRM 80\n");
                        totalPrice += 80;
                        break;
                    case "PC Mount":
                        summaryContent.append("- ").append(accessory).append("\t\t\t\tRM 200\n");
                        totalPrice += 200;
                        break;
                    case "Cup Holder":
                        summaryContent.append("- ").append(accessory).append("\t\t\t\tRM 50\n");
                        totalPrice += 50;
                        break;
                    default:
                        summaryContent.append("- ").append(accessory).append("\t\t\t\tNone\n");
                }
            }
        }

        // Total price
        summaryContent.append("\n\nTotal Price: ");
        String totalPriceFormatted = String.format("\t\t\t\t\tRM %d", totalPrice);
        summaryArea.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #000000;");
        summaryContent.append(totalPriceFormatted);

        summaryArea.setText(summaryContent.toString());
    }

    private void showCartConfirmation() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Added to Cart!");
        alert.showAndWait();
    }
}
