package com.sundevilcafeteria;

import java.util.List;
import java.util.stream.Collectors;

import com.sundevilcafeteria.models.MenuItem;
import com.sundevilcafeteria.services.MenuService;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminDashboardScreen {
    public Scene getScene(Stage stage) {
        MenuService menuService = MenuService.getInstance();
        menuService.addDemoItems(); // Ensure demo items are present if menu is empty
        BorderPane root = new BorderPane();
        Label title = new Label("Cafeteria Manager (Admin) Dashboard");
        title.setStyle("-fx-font-size: 20px; -fx-padding: 20 0 20 0;");
        root.setTop(title);
        VBox categoriesBox = new VBox(20);
        categoriesBox.setPadding(new Insets(20));
        String[] categories = {"Breakfast", "Lunch", "Dinner", "Beverages"};
        List<MenuItem> items = menuService.getAllMenuItems();
        for (String category : categories) {
            VBox catBox = new VBox(10);
            catBox.getChildren().add(new Label(category));
            for (MenuItem item : items.stream().filter(m -> m.getCategory().equals(category)).collect(Collectors.toList())) {
                HBox itemBox = new HBox(10);
                Label nameLabel = new Label(item.getName() + ": " + item.getDescription());
                Button editBtn = new Button("Edit");
                Button removeBtn = new Button("Remove");
                editBtn.setOnAction(e -> showEditDialog(item, menuService, stage));
                removeBtn.setOnAction(e -> {
                    menuService.removeMenuItem(item);
                    ScrollPane scrollPane = new ScrollPane(buildCategoriesBox(menuService, stage, root));
                    scrollPane.setFitToWidth(true);
                    scrollPane.setPrefViewportHeight(500);
                    root.setCenter(scrollPane);
                });
                itemBox.getChildren().addAll(nameLabel, editBtn, removeBtn);
                catBox.getChildren().add(itemBox);
            }
            categoriesBox.getChildren().add(catBox);
        }
        ScrollPane scrollPane = new ScrollPane(categoriesBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(500);
        root.setCenter(scrollPane);
        // Add Item button and Payment History button
        Button addButton = new Button("Add Item");
        addButton.setOnAction(e -> showAddDialog(menuService, stage, root));
        
        Button paymentHistoryButton = new Button("Payment History");
        paymentHistoryButton.setOnAction(e -> {
            PaymentHistoryScreen paymentHistoryScreen = new PaymentHistoryScreen();
            stage.setScene(paymentHistoryScreen.getScene(stage));
        });
        
        HBox buttonBox = new HBox(20);
        buttonBox.setPadding(new Insets(10));
        buttonBox.getChildren().addAll(addButton, paymentHistoryButton);
        root.setBottom(buttonBox);
        // Back button (top left)
        Button backButton = new Button("Back");
        backButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            stage.setScene(loginScreen.getScene(stage));
        });
        HBox backBox = new HBox(backButton);
        backBox.setPadding(new Insets(10));
        root.setLeft(backBox);
        return new Scene(root, 900, 700);
    }

    private VBox buildCategoriesBox(MenuService menuService, Stage stage, BorderPane root) {
        VBox categoriesBox = new VBox(20);
        categoriesBox.setPadding(new Insets(20));
        String[] categories = {"Breakfast", "Lunch", "Dinner", "Beverages"};
        List<MenuItem> items = menuService.getAllMenuItems();
        for (String category : categories) {
            VBox catBox = new VBox(10);
            catBox.getChildren().add(new Label(category));
            for (MenuItem item : items.stream().filter(m -> m.getCategory().equals(category)).collect(Collectors.toList())) {
                HBox itemBox = new HBox(10);
                Label nameLabel = new Label(item.getName() + ": " + item.getDescription());
                Button editBtn = new Button("Edit");
                Button removeBtn = new Button("Remove");
                editBtn.setOnAction(e -> showEditDialog(item, menuService, stage));
                removeBtn.setOnAction(e -> {
                    menuService.removeMenuItem(item);
                    ScrollPane scrollPane = new ScrollPane(buildCategoriesBox(menuService, stage, root));
                    scrollPane.setFitToWidth(true);
                    scrollPane.setPrefViewportHeight(500);
                    root.setCenter(scrollPane);
                });
                itemBox.getChildren().addAll(nameLabel, editBtn, removeBtn);
                catBox.getChildren().add(itemBox);
            }
            categoriesBox.getChildren().add(catBox);
        }
        return categoriesBox;
    }

    private void showAddDialog(MenuService menuService, Stage stage, BorderPane root) {
        Dialog<MenuItem> dialog = new Dialog<>();
        dialog.setTitle("Add Menu Item");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField nameField = new TextField();
        TextField descField = new TextField();
        ComboBox<String> categoryBox = new ComboBox<>(FXCollections.observableArrayList("Breakfast", "Lunch", "Dinner", "Beverages"));
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryBox, 1, 2);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return new MenuItem(nameField.getText(), descField.getText(), categoryBox.getValue());
            }
            return null;
        });
        dialog.showAndWait().ifPresent(item -> {
            menuService.addMenuItem(item);
            ScrollPane scrollPane = new ScrollPane(buildCategoriesBox(menuService, stage, root));
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefViewportHeight(500);
            root.setCenter(scrollPane);
        });
    }

    private void showEditDialog(MenuItem item, MenuService menuService, Stage stage) {
        Dialog<MenuItem> dialog = new Dialog<>();
        dialog.setTitle("Edit Menu Item");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        TextField nameField = new TextField(item.getName());
        TextField descField = new TextField(item.getDescription());
        ComboBox<String> categoryBox = new ComboBox<>(FXCollections.observableArrayList("Breakfast", "Lunch", "Dinner", "Beverages"));
        categoryBox.setValue(item.getCategory());
        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Description:"), 0, 1);
        grid.add(descField, 1, 1);
        grid.add(new Label("Category:"), 0, 2);
        grid.add(categoryBox, 1, 2);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return new MenuItem(nameField.getText(), descField.getText(), categoryBox.getValue());
            }
            return null;
        });
        dialog.showAndWait().ifPresent(edited -> {
            menuService.editMenuItem(item, edited);
            // Refresh the UI by rebuilding the categories box
            BorderPane rootPane = (BorderPane) stage.getScene().getRoot();
            ScrollPane scrollPane = new ScrollPane(buildCategoriesBox(menuService, stage, rootPane));
            scrollPane.setFitToWidth(true);
            scrollPane.setPrefViewportHeight(500);
            rootPane.setCenter(scrollPane);
        });
    }
} 