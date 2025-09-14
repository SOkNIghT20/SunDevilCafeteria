package com.sundevilcafeteria;

import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class ASUBackgroundPane extends StackPane {
    private static final String LOGO_PATH = "/asu_logo.png"; // Place asu_logo.png in resources
    private static final Color BACKGROUND_COLOR = Color.web("#fff8e1");

    public ASUBackgroundPane(VBox content) {
        // Background rectangle
        Rectangle bg = new Rectangle();
        bg.widthProperty().bind(widthProperty());
        bg.heightProperty().bind(heightProperty());
        bg.setFill(BACKGROUND_COLOR);

        // ASU logo
        Image logoImg = new Image(getClass().getResourceAsStream(LOGO_PATH));
        ImageView logoView = new ImageView(logoImg);
        logoView.setPreserveRatio(true);
        logoView.setOpacity(0.12); // Subtle watermark
        logoView.setFitWidth(400); // Adjust as needed
        logoView.setFitHeight(200); // Adjust as needed

        // Center the logo
        StackPane logoPane = new StackPane(logoView);
        logoPane.setAlignment(Pos.CENTER);

        // Main content (e.g., login form)
        content.setAlignment(Pos.CENTER);

        getChildren().addAll(bg, logoPane, content);
    }
} 