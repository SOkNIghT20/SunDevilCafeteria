package com.sundevilcafeteria;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.sundevilcafeteria.models.Payment;
import com.sundevilcafeteria.services.PaymentService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PaymentHistoryScreen {
    
    public Scene getScene(Stage stage) {
        PaymentService paymentService = PaymentService.getInstance();
        
        BorderPane root = new BorderPane();
        
        // Title
        Label title = new Label("Payment History & Revenue");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-padding: 20;");
        root.setTop(title);
        
        // Revenue summary
        double totalRevenue = paymentService.getTotalRevenue();
        Label revenueLabel = new Label(String.format("Total Revenue: $%.2f", totalRevenue));
        revenueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #27ae60; -fx-padding: 10;");
        
        // Payment history
        VBox paymentHistoryBox = new VBox(10);
        paymentHistoryBox.setPadding(new Insets(20));
        
        List<Payment> payments = paymentService.getAllPayments();
        
        if (payments.isEmpty()) {
            Label noPaymentsLabel = new Label("No payment history available.");
            noPaymentsLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #7f8c8d;");
            paymentHistoryBox.getChildren().add(noPaymentsLabel);
        } else {
            // Add header
            HBox headerBox = new HBox(20);
            headerBox.setAlignment(Pos.CENTER_LEFT);
            headerBox.setStyle("-fx-font-weight: bold; -fx-padding: 10; -fx-background-color: #ecf0f1;");
            
            Label idHeader = new Label("Payment ID");
            Label orderHeader = new Label("Order ID");
            Label customerHeader = new Label("Customer");
            Label amountHeader = new Label("Amount");
            Label methodHeader = new Label("Method");
            Label statusHeader = new Label("Status");
            Label dateHeader = new Label("Date");
            
            idHeader.setPrefWidth(120);
            orderHeader.setPrefWidth(120);
            customerHeader.setPrefWidth(100);
            amountHeader.setPrefWidth(80);
            methodHeader.setPrefWidth(100);
            statusHeader.setPrefWidth(80);
            dateHeader.setPrefWidth(120);
            
            headerBox.getChildren().addAll(idHeader, orderHeader, customerHeader, amountHeader, methodHeader, statusHeader, dateHeader);
            paymentHistoryBox.getChildren().add(headerBox);
            
            // Add payment entries
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");
            
            for (Payment payment : payments) {
                HBox paymentBox = new HBox(20);
                paymentBox.setAlignment(Pos.CENTER_LEFT);
                paymentBox.setStyle("-fx-padding: 10; -fx-border-color: #bdc3c7; -fx-border-width: 0 0 1 0;");
                
                Label idLabel = new Label(payment.getId());
                Label orderLabel = new Label(payment.getOrderId());
                Label customerLabel = new Label(payment.getCustomerName());
                Label amountLabel = new Label(String.format("$%.2f", payment.getAmount()));
                Label methodLabel = new Label(payment.getPaymentMethod());
                Label statusLabel = new Label(payment.getStatus());
                Label dateLabel = new Label(payment.getTimestamp().format(formatter));
                
                // Style status labels
                if ("COMPLETED".equals(payment.getStatus())) {
                    statusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                } else if ("FAILED".equals(payment.getStatus())) {
                    statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                } else {
                    statusLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                }
                
                // Style method labels
                if ("CREDIT_CARD".equals(payment.getPaymentMethod())) {
                    methodLabel.setStyle("-fx-text-fill: #3498db;");
                } else {
                    methodLabel.setStyle("-fx-text-fill: #0070ba;");
                }
                
                idLabel.setPrefWidth(120);
                orderLabel.setPrefWidth(120);
                customerLabel.setPrefWidth(100);
                amountLabel.setPrefWidth(80);
                methodLabel.setPrefWidth(100);
                statusLabel.setPrefWidth(80);
                dateLabel.setPrefWidth(120);
                
                paymentBox.getChildren().addAll(idLabel, orderLabel, customerLabel, amountLabel, methodLabel, statusLabel, dateLabel);
                paymentHistoryBox.getChildren().add(paymentBox);
            }
        }
        
        // Statistics
        VBox statsBox = new VBox(10);
        statsBox.setPadding(new Insets(20));
        statsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label statsTitle = new Label("Payment Statistics");
        statsTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        long totalPayments = payments.size();
        long completedPayments = payments.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count();
        long failedPayments = payments.stream().filter(p -> "FAILED".equals(p.getStatus())).count();
        long creditCardPayments = payments.stream().filter(p -> "CREDIT_CARD".equals(p.getPaymentMethod())).count();
        long paypalPayments = payments.stream().filter(p -> "PAYPAL".equals(p.getPaymentMethod())).count();
        
        Label totalPaymentsLabel = new Label("Total Payments: " + totalPayments);
        Label completedPaymentsLabel = new Label("Completed: " + completedPayments);
        Label failedPaymentsLabel = new Label("Failed: " + failedPayments);
        Label creditCardLabel = new Label("Credit Card: " + creditCardPayments);
        Label paypalLabel = new Label("PayPal: " + paypalPayments);
        
        statsBox.getChildren().addAll(statsTitle, totalPaymentsLabel, completedPaymentsLabel, failedPaymentsLabel, creditCardLabel, paypalLabel);
        
        // Layout
        VBox centerContent = new VBox(20);
        centerContent.getChildren().addAll(revenueLabel, paymentHistoryBox, statsBox);
        
        ScrollPane scrollPane = new ScrollPane(centerContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(600);
        root.setCenter(scrollPane);
        
        // Back button
        Button backButton = new Button("Back to Admin Dashboard");
        backButton.setOnAction(e -> {
            AdminDashboardScreen adminScreen = new AdminDashboardScreen();
            stage.setScene(adminScreen.getScene(stage));
        });
        
        HBox backBox = new HBox(backButton);
        backBox.setPadding(new Insets(10));
        root.setBottom(backBox);
        
        return new Scene(root, 1000, 700);
    }
} 