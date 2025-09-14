package com.sundevilcafeteria.services;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashMap;
import com.sundevilcafeteria.models.Order;
import java.io.File;
import java.io.IOException;

public class OrderService {
    private static OrderService instance;
    private final List<Order> orders = new ArrayList<>();
    private static final String ORDERS_FILE = "orders.json";
    private static final String DB_URL = "jdbc:sqlite:orders.db";
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public OrderService() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String createTable = "CREATE TABLE IF NOT EXISTS orders (" +
                    "orderId TEXT PRIMARY KEY, " +
                    "customerName TEXT, " +
                    "items TEXT, " +
                    "status TEXT, " +
                    "orderTime TEXT, " +
                    "totalAmount REAL)";
            conn.createStatement().execute(createTable);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static OrderService getInstance() {
        if (instance == null) {
            instance = new OrderService();
        }
        return instance;
    }

    public void placeOrder(Order order) {
        System.out.println("[DEBUG] Placing order: " + order.getOrderId() + ", items: " + order.getItems() + ", customer: " + order.getCustomerName());
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "INSERT INTO orders (orderId, customerName, items, status, orderTime, totalAmount) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, order.getOrderId());
            ps.setString(2, order.getCustomerName());
            ps.setString(3, objectMapper.writeValueAsString(order.getItems()));
            ps.setString(4, order.getStatus());
            ps.setString(5, order.getOrderTime().toString());
            ps.setDouble(6, order.getTotalAmount());
            ps.executeUpdate();
            System.out.println("[DEBUG] Order saved to DB: " + order.getOrderId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Order> getAllOrders() {
        System.out.println("[DEBUG] Fetching all orders from DB");
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT * FROM orders";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                orders.add(resultSetToOrder(rs));
            }
            System.out.println("[DEBUG] Total orders loaded: " + orders.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orders;
    }

    public void updateOrderStatus(Order order, String newStatus) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "UPDATE orders SET status = ? WHERE orderId = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newStatus);
            ps.setString(2, order.getOrderId());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Order getOrderById(String orderId) {
        System.out.println("[DEBUG] Fetching order by ID: " + orderId);
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            String sql = "SELECT * FROM orders WHERE orderId = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Order order = resultSetToOrder(rs);
                System.out.println("[DEBUG] Order found: " + order.getOrderId() + ", status: " + order.getStatus());
                return order;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("[DEBUG] Order not found: " + orderId);
        return null;
    }

    private Order resultSetToOrder(ResultSet rs) throws Exception {
        String orderId = rs.getString("orderId");
        String customerName = rs.getString("customerName");
        String itemsJson = rs.getString("items");
        String status = rs.getString("status");
        String orderTime = rs.getString("orderTime");
        double totalAmount = rs.getDouble("totalAmount");
        java.util.HashMap<String, Integer> items = objectMapper.readValue(itemsJson, new com.fasterxml.jackson.core.type.TypeReference<java.util.HashMap<String, Integer>>(){});
        com.sundevilcafeteria.models.Order order = new com.sundevilcafeteria.models.Order(customerName, items, status);
        order.setOrderId(orderId);
        order.setOrderTime(java.time.LocalDateTime.parse(orderTime));
        order.setTotalAmount(totalAmount);
        System.out.println("[DEBUG] Deserialized order: " + orderId + ", items: " + items + ", status: " + status);
        return order;
    }

    private void saveOrdersToFile() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(ORDERS_FILE), orders);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadOrdersFromFile() {
        try {
            File file = new File(ORDERS_FILE);
            if (file.exists()) {
                orders.clear();
                orders.addAll(objectMapper.readValue(file, new TypeReference<ArrayList<Order>>(){}));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
} 