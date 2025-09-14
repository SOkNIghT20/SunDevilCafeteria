package com.sundevilcafeteria.services;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.sundevilcafeteria.models.CreditCardInfo;
import com.sundevilcafeteria.models.Payment;

public class PaymentService {
    private static PaymentService instance;
    private List<Payment> payments = new ArrayList<>();

    private PaymentService() {}

    public static PaymentService getInstance() {
        if (instance == null) {
            instance = new PaymentService();
        }
        return instance;
    }

    public CompletableFuture<Payment> processCreditCardPayment(String orderId, double amount, 
                                                             String customerName, CreditCardInfo cardInfo) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Simulate payment processing delay
                Thread.sleep(2000);
                
                // Validate credit card information
                if (!cardInfo.isValidCardNumber()) {
                    throw new RuntimeException("Invalid card number");
                }
                
                if (!cardInfo.isValidExpiryDate()) {
                    throw new RuntimeException("Card has expired or invalid expiry date");
                }
                
                if (!cardInfo.isValidCvv()) {
                    throw new RuntimeException("Invalid CVV");
                }
                
                // Simulate payment gateway processing
                boolean paymentSuccessful = simulatePaymentGateway(cardInfo);
                
                Payment payment = new Payment(orderId, amount, "CREDIT_CARD", customerName);
                payment.setCreditCardInfo(cardInfo);
                
                if (paymentSuccessful) {
                    payment.setStatus("COMPLETED");
                } else {
                    payment.setStatus("FAILED");
                    throw new RuntimeException("Payment was declined by the bank");
                }
                
                payments.add(payment);
                return payment;
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Payment processing was interrupted", e);
            }
        });
    }

    public CompletableFuture<Payment> processPayPalPayment(String orderId, double amount, 
                                                         String customerName, String paypalEmail) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // Simulate PayPal API call delay
                Thread.sleep(1500);
                
                // Validate PayPal email
                if (paypalEmail == null || !paypalEmail.contains("@")) {
                    throw new RuntimeException("Invalid PayPal email address");
                }
                
                // Simulate PayPal payment processing
                boolean paymentSuccessful = simulatePayPalGateway(paypalEmail);
                
                Payment payment = new Payment(orderId, amount, "PAYPAL", customerName);
                payment.setPaypalEmail(paypalEmail);
                
                if (paymentSuccessful) {
                    payment.setStatus("COMPLETED");
                } else {
                    payment.setStatus("FAILED");
                    throw new RuntimeException("PayPal payment was declined");
                }
                
                payments.add(payment);
                return payment;
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Payment processing was interrupted", e);
            }
        });
    }

    private boolean simulatePaymentGateway(CreditCardInfo cardInfo) {
        // Simulate different scenarios based on card number
        String lastDigit = cardInfo.getCardNumber().substring(cardInfo.getCardNumber().length() - 1);
        
        // Cards ending in 0-7 succeed, 8-9 fail (for demo purposes)
        int lastDigitInt = Integer.parseInt(lastDigit);
        return lastDigitInt < 8;
    }

    private boolean simulatePayPalGateway(String paypalEmail) {
        // Simulate PayPal payment success/failure
        // For demo: emails containing "test" or "demo" fail, others succeed
        return !paypalEmail.toLowerCase().contains("test") && 
               !paypalEmail.toLowerCase().contains("demo");
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    public Payment getPaymentById(String paymentId) {
        return payments.stream()
                .filter(p -> p.getId().equals(paymentId))
                .findFirst()
                .orElse(null);
    }

    public List<Payment> getPaymentsByCustomer(String customerName) {
        return payments.stream()
                .filter(p -> p.getCustomerName().equals(customerName))
                .toList();
    }

    public double getTotalRevenue() {
        return payments.stream()
                .filter(p -> "COMPLETED".equals(p.getStatus()))
                .mapToDouble(Payment::getAmount)
                .sum();
    }
} 