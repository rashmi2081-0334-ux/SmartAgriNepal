package org.example.agrinepal;

import org.example.agrinepal.util.*;
import org.example.agrinepal.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        FileHandler.initializeFile();
        CropHandler.initializeFile();
        PlotHandler.initializeFile();
        CartHandler.initializeFiles();

        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 900, 620);
        scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm()
        );

        stage.setTitle("🌾 Smart AgriNepal Cooperative Management System");
        stage.setScene(scene);
        stage.setResizable(true);
        stage.show();
        BalanceHandler.initializeFile();
        PlantingHandler.initializeFile();
    }

    public static void main(String[] args) {
        launch(args);
    }
}