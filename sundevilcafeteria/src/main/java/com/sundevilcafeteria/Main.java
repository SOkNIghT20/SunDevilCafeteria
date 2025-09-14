package com.sundevilcafeteria;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        LoginScreen loginScreen = new LoginScreen();
        stage.setScene(loginScreen.getScene(stage));
        stage.setTitle("SunDevilCafeteria Login");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}