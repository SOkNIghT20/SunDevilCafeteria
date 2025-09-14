package com.sundevilcafeteria.models;

import java.time.LocalDateTime;

public class Payment {
    private String id;
    private String orderId;
    private double amount;
    private String paymentMethod; // "CREDIT_CARD" or "PAYPAL"
    private String status; // "PENDING", "COMPLETED", "FAILED"
    private LocalDateTime timestamp;
    private String customerName;
    private CreditCardInfo creditCardInfo;
    private String paypalEmail;

    public Payment(String orderId, double amount, String paymentMethod, String customerName) {
        this.id = generatePaymentId();
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = "PENDING";
        this.timestamp = LocalDateTime.now();
        this.customerName = customerName;
    }

    private String generatePaymentId() {
        return "PAY-" + System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public CreditCardInfo getCreditCardInfo() { return creditCardInfo; }
    public void setCreditCardInfo(CreditCardInfo creditCardInfo) { this.creditCardInfo = creditCardInfo; }
    
    public String getPaypalEmail() { return paypalEmail; }
    public void setPaypalEmail(String paypalEmail) { this.paypalEmail = paypalEmail; }
} 