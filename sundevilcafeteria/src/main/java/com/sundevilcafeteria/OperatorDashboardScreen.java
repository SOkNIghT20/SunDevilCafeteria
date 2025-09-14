package com.sundevilcafeteria;

import java.util.Map;

import com.sundevilcafeteria.models.MenuItem;
import com.sundevilcafeteria.models.Order;
import com.sundevilcafeteria.services.OrderService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class OperatorDashboardScreen {
    private final OrderService orderService = OrderService.getInstance();
    private final ObservableList<Order> orderList = FXCollections.observableArrayList();
    private TableView<Order> tableView;

    public void start(Stage stage) {
        stage.setTitle("Operator Dashboard - SunDevil Cafeteria");
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Order, String> customerCol = new TableColumn<>("Customer");
        customerCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCustomerName()));

        TableColumn<Order, String> itemsCol = new TableColumn<>("Items");
        itemsCol.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> entry : order.getItems().entrySet()) {
                sb.append(entry.getKey())
                  .append(" x")
                  .append(entry.getValue())
                  .append("\n");
            }
            return new javafx.beans.property.SimpleStringProperty(sb.toString().trim());
        });

        TableColumn<Order, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus()));

        TableColumn<Order, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button actionBtn = new Button();
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Order order = getTableView().getItems().get(getIndex());
                    String status = order.getStatus();
                    String nextStatus = getNextStatus(status);
                    if (nextStatus != null) {
                        actionBtn.setText(getActionButtonLabel(nextStatus));
                        actionBtn.setDisable(false);
                        actionBtn.setOnAction(e -> {
                            orderService.updateOrderStatus(order, nextStatus);
                            refreshOrders();
                        });
                        setGraphic(actionBtn);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        tableView.getColumns().addAll(customerCol, itemsCol, statusCol, actionCol);
        refreshOrders();

        root.setCenter(tableView);

        // Optionally, add a refresh button
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> refreshOrders());
        
        // Add a Back button
        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            stage.setScene(loginScreen.getScene(stage));
        });
        HBox topBar = new HBox(10, backBtn, refreshBtn);
        topBar.setSpacing(10);
        root.setTop(topBar);

        Scene scene = new Scene(root, 700, 400);
        stage.setScene(scene);
        stage.show();
    }

    private void refreshOrders() {
        // Only show orders that are not completed
        orderList.setAll(orderService.getAllOrders().stream()
            .filter(order -> !"Completed".equals(order.getStatus()))
            .toList());
        tableView.setItems(orderList);
        tableView.refresh();
    }

    // Helper to get the next status in the workflow
    private String getNextStatus(String current) {
        switch (current) {
            case "Paid":
                return "Preparing";
            case "Preparing":
                return "Ready";
            case "Ready":
                return "Delivered";
            case "Delivered":
                return "Completed";
            default:
                return null;
        }
    }

    // Helper to get button label for next status
    private String getActionButtonLabel(String nextStatus) {
        switch (nextStatus) {
            case "Preparing":
                return "Mark as Preparing";
            case "Ready":
                return "Mark as Ready";
            case "Delivered":
                return "Mark as Delivered";
            case "Completed":
                return "Complete Order";
            default:
                return "Update";
        }
    }
} 