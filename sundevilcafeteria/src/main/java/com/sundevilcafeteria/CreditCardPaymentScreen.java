package com.sundevilcafeteria;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.sundevilcafeteria.models.CreditCardInfo;
import com.sundevilcafeteria.models.MenuItem;
import com.sundevilcafeteria.models.Order;
import com.sundevilcafeteria.services.MenuService;
import com.sundevilcafeteria.services.OrderService;
import com.sundevilcafeteria.services.PaymentService;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CreditCardPaymentScreen {
    private final Map<String, Integer> cart;
    private final String customerName;
    private final double totalAmount;
    
    private TextField cardNumberField;
    private TextField cardholderNameField;
    private ComboBox<String> expiryMonthCombo;
    private ComboBox<String> expiryYearCombo;
    private PasswordField cvvField;
    private ComboBox<String> cardTypeCombo;
    private Button payButton;
    private ProgressIndicator progressIndicator;

    public CreditCardPaymentScreen(Map<String, Integer> cart, String customerName, double totalAmount) {
        this.cart = cart;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
    }

    public Scene getScene(Stage stage) {
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 30;");

        // Title
        Label titleLabel = new Label("Credit Card Payment");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label amountLabel = new Label(String.format("Total Amount: $%.2f", totalAmount));
        amountLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // Credit card form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        // Card number
        Label cardNumberLabel = new Label("Card Number:");
        cardNumberField = new TextField();
        cardNumberField.setPromptText("e.g. 4111 1111 1111 1111 (VISA test, ends in 0-7)");
        cardNumberField.setPrefWidth(250);
        cardNumberField.setTooltip(new javafx.scene.control.Tooltip("Use a valid card number (e.g., 4111 1111 1111 1111 for VISA test). For demo, card numbers ending in 0-7 will succeed."));
        form.add(cardNumberLabel, 0, 0);
        form.add(cardNumberField, 1, 0);

        // Cardholder name
        Label cardholderLabel = new Label("Cardholder Name:");
        cardholderNameField = new TextField();
        cardholderNameField.setPromptText("John Doe");
        cardholderNameField.setPrefWidth(250);
        form.add(cardholderLabel, 0, 1);
        form.add(cardholderNameField, 1, 1);

        // Card type
        Label cardTypeLabel = new Label("Card Type:");
        cardTypeCombo = new ComboBox<>();
        cardTypeCombo.getItems().addAll("VISA", "MASTERCARD", "AMEX", "DISCOVER");
        cardTypeCombo.setValue("VISA");
        cardTypeCombo.setPrefWidth(250);
        form.add(cardTypeLabel, 0, 2);
        form.add(cardTypeCombo, 1, 2);

        // Expiry month
        Label expiryMonthLabel = new Label("Expiry Month:");
        expiryMonthCombo = new ComboBox<>();
        for (int i = 1; i <= 12; i++) {
            expiryMonthCombo.getItems().add(String.format("%02d", i));
        }
        expiryMonthCombo.setValue("01");
        expiryMonthCombo.setPrefWidth(120);
        form.add(expiryMonthLabel, 0, 3);
        form.add(expiryMonthCombo, 1, 3);

        // Expiry year
        Label expiryYearLabel = new Label("Expiry Year:");
        expiryYearCombo = new ComboBox<>();
        int currentYear = java.time.Year.now().getValue();
        for (int i = currentYear; i <= currentYear + 10; i++) {
            expiryYearCombo.getItems().add(String.valueOf(i));
        }
        expiryYearCombo.setValue(String.valueOf(currentYear + 1));
        expiryYearCombo.setPrefWidth(120);
        form.add(expiryYearLabel, 0, 4);
        form.add(expiryYearCombo, 1, 4);

        // CVV
        Label cvvLabel = new Label("CVV:");
        cvvField = new PasswordField();
        cvvField.setPromptText("123");
        cvvField.setPrefWidth(120);
        form.add(cvvLabel, 0, 5);
        form.add(cvvField, 1, 5);

        // Progress indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(50, 50);

        // Pay button
        payButton = new Button("Pay Now");
        payButton.setMinWidth(200);
        payButton.setMinHeight(40);
        payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 5;");
        
        payButton.setOnMouseEntered(e -> payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #229954; -fx-text-fill: white; -fx-background-radius: 5;"));
        payButton.setOnMouseExited(e -> payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 5;"));
        
        payButton.setOnAction(e -> processPayment(stage));

        // Back button
        Button backButton = new Button("Back");
        backButton.setOnAction(e -> {
            PaymentSelectionScreen paymentSelectionScreen = new PaymentSelectionScreen(cart, customerName, totalAmount);
            stage.setScene(paymentSelectionScreen.getScene(stage));
        });

        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(backButton, payButton);

        content.getChildren().addAll(
            titleLabel,
            amountLabel,
            form,
            progressIndicator,
            buttonBox
        );

        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(content);

        return new Scene(borderPane, 500, 700);
    }

    private void processPayment(Stage stage) {
        // Validate form
        if (!validateForm()) {
            return;
        }

        // Show progress
        progressIndicator.setVisible(true);
        payButton.setDisable(true);

        // Create credit card info
        CreditCardInfo cardInfo = new CreditCardInfo(
            cardNumberField.getText().replaceAll("\\s", ""),
            cardholderNameField.getText(),
            expiryMonthCombo.getValue(),
            expiryYearCombo.getValue(),
            cvvField.getText(),
            cardTypeCombo.getValue()
        );

        // Create order first
        Order order = new Order(customerName, cart, "PENDING");
        OrderService orderService = OrderService.getInstance();
        orderService.placeOrder(order);

        // Process payment
        PaymentService paymentService = PaymentService.getInstance();
        CompletableFuture<com.sundevilcafeteria.models.Payment> paymentFuture = 
            paymentService.processCreditCardPayment(order.getOrderId(), totalAmount, customerName, cardInfo);

        paymentFuture.thenAccept(payment -> {
            Platform.runLater(() -> {
                progressIndicator.setVisible(false);
                payButton.setDisable(false);

                if ("COMPLETED".equals(payment.getStatus())) {
                    // Update order status to 'Paid'
                    orderService.updateOrderStatus(order, "Paid");
                    // Ensure file write is complete and reload order
                    try { Thread.sleep(100); } catch (InterruptedException ignored) {}
                    Order reloadedOrder = orderService.getOrderById(order.getOrderId());
                    showSuccessDialog(stage, reloadedOrder != null ? reloadedOrder.getOrderId() : order.getOrderId());
                } else {
                    showErrorDialog("Payment failed: " + payment.getStatus() + "\nPlease use a valid card number (e.g., 4111 1111 1111 1111 for VISA test). For demo, card numbers ending in 0-7 will succeed.");
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                progressIndicator.setVisible(false);
                payButton.setDisable(false);
                showErrorDialog("Payment failed: " + throwable.getMessage() + "\nPlease use a valid card number (e.g., 4111 1111 1111 1111 for VISA test). For demo, card numbers ending in 0-7 will succeed.");
            });
            return null;
        });
    }

    private boolean validateForm() {
        if (cardNumberField.getText().trim().isEmpty()) {
            showErrorDialog("Please enter card number");
            return false;
        }

        if (cardholderNameField.getText().trim().isEmpty()) {
            showErrorDialog("Please enter cardholder name");
            return false;
        }

        if (cvvField.getText().trim().isEmpty()) {
            showErrorDialog("Please enter CVV");
            return false;
        }

        // Basic card number validation (should be 13-19 digits)
        String cardNumber = cardNumberField.getText().replaceAll("\\s", "");
        if (!cardNumber.matches("\\d{13,19}")) {
            showErrorDialog("Please enter a valid card number");
            return false;
        }

        // CVV validation
        String cvv = cvvField.getText();
        if ("AMEX".equals(cardTypeCombo.getValue())) {
            if (!cvv.matches("\\d{4}")) {
                showErrorDialog("American Express CVV must be 4 digits");
                return false;
            }
        } else {
            if (!cvv.matches("\\d{3}")) {
                showErrorDialog("CVV must be 3 digits");
                return false;
            }
        }

        return true;
    }

    private void showSuccessDialog(Stage stage, String orderId) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment Successful");
        alert.setHeaderText("Thank you for your payment!");
        alert.setContentText("Your order has been placed successfully. You can now track your order status.");
        alert.showAndWait();
        
        // Go to order status screen
        CustomerOrderStatusScreen statusScreen = new CustomerOrderStatusScreen(orderId, customerName);
        stage.setScene(statusScreen.getScene(stage));
    }

    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Error");
        alert.setHeaderText("Payment Failed");
        alert.setContentText(message);
        alert.showAndWait();
    }
} 