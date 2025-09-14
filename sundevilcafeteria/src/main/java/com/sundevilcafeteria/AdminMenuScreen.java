package com.sundevilcafeteria;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class AdminMenuScreen {
    public Scene getScene() {
        VBox layout = new VBox(20);
        layout.getChildren().add(new Label("Welcome, Admin! Here you can change the menu:"));
        // TODO: Add admin controls here
        return new Scene(layout, 400, 300);
    }
} 