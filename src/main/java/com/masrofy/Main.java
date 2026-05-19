package com.masrofy;

import com.masrofy.repository.DatabaseManager;
import com.masrofy.ui.PinScreen;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Main entry point for Masrofy application
 * @author Team Coders
 * @version 1.0
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        DatabaseManager.getInstance().initializeDatabase();

        // Full Screen
        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(400);
        primaryStage.setMinHeight(600);

        new PinScreen(primaryStage).show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}