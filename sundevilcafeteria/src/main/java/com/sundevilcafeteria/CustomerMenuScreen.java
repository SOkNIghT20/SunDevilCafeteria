package com.sundevilcafeteria;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.sundevilcafeteria.models.MenuItem;
import com.sundevilcafeteria.services.MenuService;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerMenuScreen {
    private final Map<String, Integer> cart = new LinkedHashMap<>();
    private Button checkoutButton;
    private Button cartButton;

    public Scene getScene(String mealType, String customerName, Stage stage) {
        MenuService menuService = MenuService.getInstance();
        menuService.addDemoItems(); // Ensure demo items are present if menu is empty
        // Top bar with cart button
        HBox topBar = new HBox();
        Region spacer = new Region();
        cartButton = new Button("Cart (0)");
        cartButton.setStyle("-fx-font-size: 14px; -fx-padding: 6 16;");
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.getChildren().addAll(spacer, cartButton);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setStyle("-fx-padding: 10 10 0 10;");

        VBox content = new VBox(20);
        content.getChildren().add(new Label("Welcome, " + customerName + "! Browse and order from the menu below:"));
        content.setAlignment(Pos.TOP_CENTER);
        content.setStyle("-fx-padding: 0 20 0 20;");

        Accordion menuAccordion = new Accordion();
        menuAccordion.setMaxWidth(Double.MAX_VALUE);
        menuAccordion.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(menuAccordion, Priority.ALWAYS);

        // Group menu items by category
        List<MenuItem> items = menuService.getAllMenuItems();
        if ("Breakfast".equals(mealType)) {
            VBox breakfastBox = new VBox(10);
            items.stream().filter(i -> "Breakfast".equals(i.getCategory()))
                .forEach(i -> breakfastBox.getChildren().add(menuItem(i.getName(), i.getDescription(), i.getPrice())));
            ScrollPane breakfastScroll = new ScrollPane(breakfastBox);
            breakfastScroll.setFitToWidth(true);
            breakfastScroll.setPrefViewportHeight(400);
            menuAccordion.getPanes().add(new TitledPane("Breakfast", breakfastScroll));
        } else if ("Lunch".equals(mealType)) {
            VBox lunchBox = new VBox(10);
            items.stream().filter(i -> "Lunch".equals(i.getCategory()))
                .forEach(i -> lunchBox.getChildren().add(menuItem(i.getName(), i.getDescription(), i.getPrice())));
            ScrollPane lunchScroll = new ScrollPane(lunchBox);
            lunchScroll.setFitToWidth(true);
            lunchScroll.setPrefViewportHeight(400);
            menuAccordion.getPanes().add(new TitledPane("Lunch", lunchScroll));
        } else if ("Dinner".equals(mealType)) {
            VBox dinnerBox = new VBox(10);
            items.stream().filter(i -> "Dinner".equals(i.getCategory()))
                .forEach(i -> dinnerBox.getChildren().add(menuItem(i.getName(), i.getDescription(), i.getPrice())));
            ScrollPane dinnerScroll = new ScrollPane(dinnerBox);
            dinnerScroll.setFitToWidth(true);
            dinnerScroll.setPrefViewportHeight(400);
            menuAccordion.getPanes().add(new TitledPane("Dinner", dinnerScroll));
        }

        // Beverages (always shown)
        VBox beveragesBox = new VBox(10);
        items.stream().filter(i -> "Beverages".equals(i.getCategory()))
            .forEach(i -> beveragesBox.getChildren().add(menuItem(i.getName(), i.getDescription(), i.getPrice())));
        ScrollPane beveragesScroll = new ScrollPane(beveragesBox);
        beveragesScroll.setFitToWidth(true);
        beveragesScroll.setPrefViewportHeight(400);
        menuAccordion.getPanes().add(new TitledPane("Beverages", beveragesScroll));

        content.getChildren().add(menuAccordion);
        VBox.setVgrow(menuAccordion, Priority.ALWAYS);

        // Back button at lower left
        Button backButton = new Button("Back");
        backButton.setOnAction(e -> {
            CustomerMealTypeSelectionScreen mealTypeScreen = new CustomerMealTypeSelectionScreen();
            stage.setScene(mealTypeScreen.getScene(stage, customerName));
        });
        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.BOTTOM_LEFT);
        backBox.setStyle("-fx-padding: 0 0 10 10;");

        // Checkout button at lower right
        checkoutButton = new Button("Checkout");
        checkoutButton.setStyle("-fx-font-size: 14px; -fx-padding: 6 16;");
        checkoutButton.setDisable(true);
        checkoutButton.setOnAction(e -> showCheckoutDialog(stage, customerName));
        HBox checkoutBox = new HBox(checkoutButton);
        checkoutBox.setAlignment(Pos.BOTTOM_RIGHT);
        checkoutBox.setStyle("-fx-padding: 0 10 10 0;");

        // Bottom bar with back and checkout
        BorderPane bottomBar = new BorderPane();
        bottomBar.setLeft(backBox);
        bottomBar.setRight(checkoutBox);

        BorderPane borderPane = new BorderPane();
        borderPane.setTop(topBar);
        borderPane.setCenter(content);
        borderPane.setBottom(bottomBar);

        cartButton.setOnAction(e -> showCartDialog(stage));

        return new Scene(borderPane, 900, 750);
    }

    private VBox menuItem(String name, String description, double price) {
        Label nameLabel = new Label(name + "  $" + String.format("%.2f", price));
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label descLabel = new Label(description);
        descLabel.setWrapText(true);
        Spinner<Integer> quantitySpinner = new Spinner<>();
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        quantitySpinner.setPrefWidth(60);
        Button addToCartButton = new Button("Add to Cart");
        addToCartButton.setOnAction(e -> {
            int qty = quantitySpinner.getValue();
            cart.put(name, cart.getOrDefault(name, 0) + qty);
            updateCartButton();
            checkoutButton.setDisable(cart.isEmpty());
        });
        HBox actionBox = new HBox(10, new Label("Qty:"), quantitySpinner, addToCartButton);
        VBox box = new VBox(2, nameLabel, descLabel, actionBox);
        box.setStyle("-fx-padding: 8; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5; -fx-background-color: #fafafa;");
        return box;
    }

    private void updateCartButton() {
        int total = cart.values().stream().mapToInt(Integer::intValue).sum();
        cartButton.setText("Cart (" + total + ")");
    }

    private void showCartDialog(Stage stage) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Your Cart");
        VBox cartBox = new VBox(10);
        updateCartBox(cartBox, dialog, stage);
        dialog.getDialogPane().setContent(cartBox);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void updateCartBox(VBox cartBox, Dialog<Void> dialog, Stage stage) {
        cartBox.getChildren().clear();
        if (cart.isEmpty()) {
            cartBox.getChildren().add(new Label("Your cart is empty."));
        } else {
            for (Map.Entry<String, Integer> entry : cart.entrySet()) {
                HBox itemBox = new HBox(10);
                Label itemLabel = new Label(entry.getKey() + " x" + entry.getValue());
                Spinner<Integer> removeQtySpinner = new Spinner<>();
                removeQtySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, entry.getValue(), 1));
                removeQtySpinner.setPrefWidth(60);
                Button removeBtn = new Button("Remove");
                removeBtn.setOnAction(e -> {
                    int removeQty = removeQtySpinner.getValue();
                    int currentQty = cart.get(entry.getKey());
                    if (removeQty >= currentQty) {
                        cart.remove(entry.getKey());
                    } else {
                        cart.put(entry.getKey(), currentQty - removeQty);
                    }
                    updateCartButton();
                    checkoutButton.setDisable(cart.isEmpty());
                    updateCartBox(cartBox, dialog, stage);
                });
                itemBox.getChildren().addAll(itemLabel, new Label("Qty:"), removeQtySpinner, removeBtn);
                cartBox.getChildren().add(itemBox);
            }
        }
    }

    private void showCheckoutDialog(Stage stage, String customerName) {
        // Calculate total amount
        double totalAmount = 0.0;
        MenuService menuService = MenuService.getInstance();
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            MenuItem item = menuService.getAllMenuItems().stream()
                .filter(i -> i.getName().equals(entry.getKey()))
                .findFirst().orElse(null);
            if (item != null) {
                totalAmount += item.getPrice() * entry.getValue();
            }
        }
        
        // Navigate to payment selection screen
        PaymentSelectionScreen paymentSelectionScreen = new PaymentSelectionScreen(cart, customerName, totalAmount);
        stage.setScene(paymentSelectionScreen.getScene(stage));
    }
} 