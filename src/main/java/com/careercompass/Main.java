package com.careercompass;

import com.careercompass.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main application entry point for CareerCompass AI.
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) -> {
            System.err.println("[CareerCompass AI] Uncaught exception in JavaFX Application Thread: " + throwable.getMessage());
            throwable.printStackTrace();
        });

        SceneManager.init(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
