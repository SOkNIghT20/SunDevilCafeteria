package com.sundevilcafeteria;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginScreen {
    public Scene getScene(Stage stage) {
        // Logo (prominent)
        ImageView logoView = new ImageView(new Image(getClass().getResourceAsStream("/asu_logo.png")));
        logoView.setPreserveRatio(true);
        logoView.setFitWidth(320);
        logoView.setOpacity(0.35);
        VBox logoBox = new VBox(logoView);
        logoBox.setAlignment(Pos.CENTER);
        logoBox.setPadding(new Insets(0, 0, 20, 0));

        // Login form (center)
        VBox formBox = new VBox(16);
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle("-fx-background-color: transparent;");
        Label loginLabel = new Label("Cafeteria Service Login");
        loginLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2b2b2b;");
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");
        nameField.setStyle("-fx-background-color: #fff; -fx-border-color: #b0b0b0; -fx-border-radius: 5; -fx-padding: 8; -fx-font-size: 16px;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password/Operator Code");
        passwordField.setStyle("-fx-background-color: #fff; -fx-border-color: #b0b0b0; -fx-border-radius: 5; -fx-padding: 8; -fx-font-size: 16px;");
        passwordField.setVisible(false);
        Button loginBtn = new Button("Login");
        loginBtn.setStyle("-fx-background-color: #1da8a4; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 8; -fx-padding: 8 24;");
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 14px;");
        formBox.getChildren().addAll(loginLabel, nameField, passwordField, loginBtn, errorLabel);

        // Role selection (bottom right)
        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton operatorRadio = new RadioButton("Operator");
        RadioButton adminRadio = new RadioButton("Admin");
        operatorRadio.setToggleGroup(roleGroup);
        adminRadio.setToggleGroup(roleGroup);
        HBox roleBox = new HBox(18, operatorRadio, adminRadio);
        roleBox.setAlignment(Pos.CENTER_RIGHT);
        roleBox.setPadding(new Insets(0, 30, 30, 0));

        // Layout
        BorderPane borderPane = new BorderPane();
        borderPane.setTop(logoBox);
        borderPane.setCenter(formBox);
        borderPane.setBottom(roleBox);
        borderPane.setStyle("-fx-background-color: #fff;");

        // Dynamic field visibility
        roleGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) {
                passwordField.setVisible(false);
                passwordField.clear();
            } else {
                passwordField.setVisible(true);
            }
        });

        // Login button action
        loginBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String password = passwordField.getText();
            Toggle selected = roleGroup.getSelectedToggle();
            if (selected == null) {
                // Customer login
                if (name.isEmpty()) {
                    errorLabel.setText("Name is required.");
                } else {
                    errorLabel.setText("");
                    CustomerMealTypeSelectionScreen mealTypeScreen = new CustomerMealTypeSelectionScreen();
                    stage.setScene(mealTypeScreen.getScene(stage, name));
                }
            } else if (selected == operatorRadio) {
                if (name.isEmpty()) {
                    errorLabel.setText("Name is required.");
                } else if (password.isEmpty()) {
                    errorLabel.setText("Operator Code is required.");
                } else {
                    errorLabel.setText("");
                    OperatorDashboardScreen operatorScreen = new OperatorDashboardScreen();
                    operatorScreen.start(stage);
                }
            } else if (selected == adminRadio) {
                if (name.isEmpty()) {
                    errorLabel.setText("Name is required.");
                } else if (password.isEmpty()) {
                    errorLabel.setText("Password is required for admin.");
                } else {
                    errorLabel.setText("");
                    AdminDashboardScreen adminScreen = new AdminDashboardScreen();
                    stage.setScene(adminScreen.getScene(stage));
                }
            }
        });

        return new Scene(borderPane, 800, 600);
    }
} 