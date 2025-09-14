package com.sundevilcafeteria;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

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
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PayPalPaymentScreen {
    private final Map<String, Integer> cart;
    private final String customerName;
    private final double totalAmount;
    
    private TextField paypalEmailField;
    private PasswordField paypalPasswordField;
    private Button payButton;
    private ProgressIndicator progressIndicator;

    public PayPalPaymentScreen(Map<String, Integer> cart, String customerName, double totalAmount) {
        this.cart = cart;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
    }

    public Scene getScene(Stage stage) {
        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 30;");

        // Title
        Label titleLabel = new Label("PayPal Payment");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label amountLabel = new Label(String.format("Total Amount: $%.2f", totalAmount));
        amountLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // PayPal logo/icon placeholder
        Label paypalIcon = new Label("PayPal");
        paypalIcon.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #0070ba;");

        // PayPal form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);

        // PayPal email
        Label emailLabel = new Label("PayPal Email:");
        paypalEmailField = new TextField();
        paypalEmailField.setPromptText("your.email@example.com");
        paypalEmailField.setPrefWidth(250);
        form.add(emailLabel, 0, 0);
        form.add(paypalEmailField, 1, 0);

        // PayPal password (for demo purposes - in real app this would redirect to PayPal)
        Label passwordLabel = new Label("PayPal Password:");
        paypalPasswordField = new PasswordField();
        paypalPasswordField.setPromptText("Enter your PayPal password");
        paypalPasswordField.setPrefWidth(250);
        form.add(passwordLabel, 0, 1);
        form.add(paypalPasswordField, 1, 1);

        // Progress indicator
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(50, 50);

        // Pay button
        payButton = new Button("Pay with PayPal");
        payButton.setMinWidth(200);
        payButton.setMinHeight(40);
        payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #0070ba; -fx-text-fill: white; -fx-background-radius: 5;");
        
        payButton.setOnMouseEntered(e -> payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #005ea6; -fx-text-fill: white; -fx-background-radius: 5;"));
        payButton.setOnMouseExited(e -> payButton.setStyle("-fx-font-size: 16px; -fx-background-color: #0070ba; -fx-text-fill: white; -fx-background-radius: 5;"));
        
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
            paypalIcon,
            form,
            progressIndicator,
            buttonBox
        );

        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(content);

        return new Scene(borderPane, 500, 600);
    }

    private void processPayment(Stage stage) {
        // Validate form
        if (!validateForm()) {
            return;
        }

        // Show progress
        progressIndicator.setVisible(true);
        payButton.setDisable(true);

        // Create order first
        Order order = new Order(customerName, cart, "PENDING");
        OrderService orderService = OrderService.getInstance();
        orderService.placeOrder(order);

        // Process PayPal payment
        PaymentService paymentService = PaymentService.getInstance();
        CompletableFuture<com.sundevilcafeteria.models.Payment> paymentFuture = 
            paymentService.processPayPalPayment(order.getOrderId(), totalAmount, customerName, paypalEmailField.getText());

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
                    showErrorDialog("PayPal payment failed: " + payment.getStatus());
                }
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                progressIndicator.setVisible(false);
                payButton.setDisable(false);
                showErrorDialog("PayPal payment failed: " + throwable.getMessage());
            });
            return null;
        });
    }

    private boolean validateForm() {
        if (paypalEmailField.getText().trim().isEmpty()) {
            showErrorDialog("Please enter your PayPal email address");
            return false;
        }

        if (paypalPasswordField.getText().trim().isEmpty()) {
            showErrorDialog("Please enter your PayPal password");
            return false;
        }

        // Basic email validation
        String email = paypalEmailField.getText().trim();
        if (!email.contains("@") || !email.contains(".")) {
            showErrorDialog("Please enter a valid email address");
            return false;
        }

        return true;
    }

    private void showSuccessDialog(Stage stage, String orderId) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("PayPal Payment Successful");
        alert.setHeaderText("Thank you for your payment!");
        alert.setContentText("Your order has been placed successfully. You can now track your order status.");
        alert.showAndWait();
        
        // Go to order status screen
        CustomerOrderStatusScreen statusScreen = new CustomerOrderStatusScreen(orderId, customerName);
        stage.setScene(statusScreen.getScene(stage));
    }

    private void showErrorDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("PayPal Payment Error");
        alert.setHeaderText("Payment Failed");
        alert.setContentText(message);
        alert.showAndWait();
    }
} 