package com.sundevilcafeteria;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerMealTypeSelectionScreen {
    public Scene getScene(Stage stage, String customerName) {
        Button breakfastBtn = new Button("Breakfast");
        Button lunchBtn = new Button("Lunch");
        Button dinnerBtn = new Button("Dinner");
        breakfastBtn.setMinWidth(200);
        lunchBtn.setMinWidth(200);
        dinnerBtn.setMinWidth(200);
        breakfastBtn.setStyle("-fx-font-size: 18px;");
        lunchBtn.setStyle("-fx-font-size: 18px;");
        dinnerBtn.setStyle("-fx-font-size: 18px;");

        breakfastBtn.setOnAction(e -> {
            CustomerMenuScreen menuScreen = new CustomerMenuScreen();
            stage.setScene(menuScreen.getScene("Breakfast", customerName, stage));
        });
        lunchBtn.setOnAction(e -> {
            CustomerMenuScreen menuScreen = new CustomerMenuScreen();
            stage.setScene(menuScreen.getScene("Lunch", customerName, stage));
        });
        dinnerBtn.setOnAction(e -> {
            CustomerMenuScreen menuScreen = new CustomerMenuScreen();
            stage.setScene(menuScreen.getScene("Dinner", customerName, stage));
        });

        Button backButton = new Button("Back to Login");
        backButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            stage.setScene(loginScreen.getScene(stage));
        });

        VBox layout = new VBox(30);
        layout.setStyle("-fx-padding: 40; -fx-alignment: center;");
        layout.getChildren().addAll(breakfastBtn, lunchBtn, dinnerBtn);
        BorderPane borderPane = new BorderPane();
        borderPane.setCenter(layout);
        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.BOTTOM_LEFT);
        backBox.setStyle("-fx-padding: 0 0 10 10;");
        borderPane.setBottom(backBox);
        return new Scene(borderPane, 400, 350);
    }
} 