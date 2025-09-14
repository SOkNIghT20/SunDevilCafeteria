package com.sundevilcafeteria.models;

import java.time.LocalDateTime;
import java.util.Map;
import com.sundevilcafeteria.services.MenuService;
import com.sundevilcafeteria.models.MenuItem;

public class Order {
    private String orderId;
    private String customerName;
    private Map<String, Integer> items;
    private String status;
    private LocalDateTime orderTime;
    private double totalAmount;

    public Order(String customerName, Map<String, Integer> items, String status) {
        this.orderId = generateOrderId();
        this.customerName = customerName;
        this.items = items;
        this.status = status;
        this.orderTime = LocalDateTime.now();
        this.totalAmount = calculateTotalAmount();
    }

    private String generateOrderId() {
        return "ORD-" + System.currentTimeMillis();
    }

    private double calculateTotalAmount() {
        if (items == null) return 0.0;
        MenuService menuService = MenuService.getInstance();
        return items.entrySet().stream()
                .mapToDouble(entry -> {
                    String itemName = entry.getKey();
                    int quantity = entry.getValue();
                    double price = menuService.getAllMenuItems().stream()
                        .filter(i -> i.getName().equals(itemName))
                        .mapToDouble(MenuItem::getPrice)
                        .findFirst().orElse(12.99);
                    return price * quantity;
                })
                .sum();
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public Map<String, Integer> getItems() { return items; }
    public void setItems(Map<String, Integer> items) { 
        this.items = items; 
        this.totalAmount = calculateTotalAmount();
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalDateTime orderTime) { this.orderTime = orderTime; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
} 