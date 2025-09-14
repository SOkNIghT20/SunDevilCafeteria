package com.sundevilcafeteria;

import com.sundevilcafeteria.models.Order;
import com.sundevilcafeteria.services.OrderService;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerOrderStatusScreen {
    private final String orderId;
    private final String customerName;
    private Label statusLabel;
    private volatile boolean autoRefresh = true;

    public CustomerOrderStatusScreen(String orderId, String customerName) {
        this.orderId = orderId;
        this.customerName = customerName;
    }

    public Scene getScene(Stage stage) {
        VBox content = new VBox(30);
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-padding: 60;");

        Label successLabel = new Label("Payment Successful");
        successLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        Label orderLabel = new Label("Order for: " + customerName);
        orderLabel.setStyle("-fx-font-size: 18px; -fx-padding: 10;");

        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-padding: 20; -fx-text-fill: #2980b9;");
        updateStatus();

        Button refreshBtn = new Button("Refresh Status");
        refreshBtn.setOnAction(e -> updateStatus());

        Button doneBtn = new Button("Done");
        doneBtn.setOnAction(e -> {
            autoRefresh = false;
            LoginScreen loginScreen = new LoginScreen();
            stage.setScene(loginScreen.getScene(stage));
        });

        content.getChildren().addAll(successLabel, orderLabel, statusLabel, refreshBtn, doneBtn);

        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(content);

        // Auto-refresh every 5 seconds
        autoRefresh = true;
        new Thread(() -> {
            while (autoRefresh) {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException ignored) {}
                Platform.runLater(this::updateStatus);
            }
        }).start();

        return new Scene(borderPane, 500, 400);
    }

    private void updateStatus() {
        OrderService orderService = OrderService.getInstance();
        Order order = orderService.getOrderById(orderId);
        if (order != null) {
            statusLabel.setText("Order Status: " + order.getStatus());
        } else {
            statusLabel.setText("Order not found.");
        }
    }
} 