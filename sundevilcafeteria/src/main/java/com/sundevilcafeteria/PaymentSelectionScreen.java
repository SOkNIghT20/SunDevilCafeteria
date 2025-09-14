package com.sundevilcafeteria;

import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PaymentSelectionScreen {
    private final Map<String, Integer> cart;
    private final String customerName;
    private final double totalAmount;

    public PaymentSelectionScreen(Map<String, Integer> cart, String customerName, double totalAmount) {
        this.cart = cart;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
    }

    public Scene getScene(Stage stage) {
        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 40;");

        // Order summary
        Label titleLabel = new Label("Payment Method Selection");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label summaryLabel = new Label("Order Summary for " + customerName);
        summaryLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        VBox orderSummary = new VBox(5);
        orderSummary.setStyle("-fx-padding: 15; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5; -fx-background-color: #f9f9f9;");
        
        for (Map.Entry<String, Integer> entry : cart.entrySet()) {
            Label itemLabel = new Label(entry.getKey() + " x" + entry.getValue());
            itemLabel.setStyle("-fx-font-size: 14px;");
            orderSummary.getChildren().add(itemLabel);
        }
        
        Label totalLabel = new Label(String.format("Total Amount: $%.2f", totalAmount));
        totalLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        // Payment method buttons
        Button creditCardBtn = new Button("Pay with Credit Card");
        creditCardBtn.setMinWidth(250);
        creditCardBtn.setMinHeight(50);
        creditCardBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5;");
        
        Button paypalBtn = new Button("Pay with PayPal");
        paypalBtn.setMinWidth(250);
        paypalBtn.setMinHeight(50);
        paypalBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #0070ba; -fx-text-fill: white; -fx-background-radius: 5;");
        
        // Button hover effects
        creditCardBtn.setOnMouseEntered(e -> creditCardBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #2980b9; -fx-text-fill: white; -fx-background-radius: 5;"));
        creditCardBtn.setOnMouseExited(e -> creditCardBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5;"));
        
        paypalBtn.setOnMouseEntered(e -> paypalBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #005ea6; -fx-text-fill: white; -fx-background-radius: 5;"));
        paypalBtn.setOnMouseExited(e -> paypalBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #0070ba; -fx-text-fill: white; -fx-background-radius: 5;"));
        
        // Button actions
        creditCardBtn.setOnAction(e -> {
            CreditCardPaymentScreen creditCardScreen = new CreditCardPaymentScreen(cart, customerName, totalAmount);
            stage.setScene(creditCardScreen.getScene(stage));
        });
        
        paypalBtn.setOnAction(e -> {
            PayPalPaymentScreen paypalScreen = new PayPalPaymentScreen(cart, customerName, totalAmount);
            stage.setScene(paypalScreen.getScene(stage));
        });
        
        // Back button
        Button backButton = new Button("Back to Menu");
        backButton.setOnAction(e -> {
            CustomerMealTypeSelectionScreen mealTypeScreen = new CustomerMealTypeSelectionScreen();
            stage.setScene(mealTypeScreen.getScene(stage, customerName));
        });
        
        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.BOTTOM_LEFT);
        backBox.setStyle("-fx-padding: 0 0 10 10;");
        
        content.getChildren().addAll(
            titleLabel,
            summaryLabel,
            orderSummary,
            totalLabel,
            creditCardBtn,
            paypalBtn
        );
        
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(content);
        borderPane.setBottom(backBox);
        
        return new Scene(borderPane, 500, 600);
    }
} 