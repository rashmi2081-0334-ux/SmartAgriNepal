package org.example.agrinepal.controller;

import org.example.agrinepal.model.User;
import org.example.agrinepal.util.FileHandler;
import org.example.agrinepal.util.Validator;
import org.example.agrinepal.view.DashboardView;
import org.example.agrinepal.view.RegisterView;
import org.example.agrinepal.MainApp;
import javafx.scene.Scene;

public class LoginController {

    public String handleLogin(String username, String password) {
        if (Validator.isNullOrEmpty(username) || Validator.isNullOrEmpty(password))
            return "Please fill in both username and password.";

        User user = FileHandler.authenticate(username.trim(), password);
        if (user == null)
            return "Invalid username or password.";

        // Block pending farmers
        if ("Farmer".equals(user.getRole()) && "pending".equals(user.getStatus()))
            return "Your account is awaiting admin approval. Please try again later.";

        DashboardView dashboardView = new DashboardView(user);
        Scene scene = new Scene(dashboardView.getView());
        scene.getStylesheets().add(
                MainApp.class.getResource("/styles.css").toExternalForm()
        );
        MainApp.primaryStage.setScene(scene);
        MainApp.primaryStage.setMaximized(true);
        return null;
    }

    public void goToRegister() {
        RegisterView registerView = new RegisterView();
        Scene scene = new Scene(registerView.getView(), 900, 700);
        scene.getStylesheets().add(
                MainApp.class.getResource("/styles.css").toExternalForm()
        );
        MainApp.primaryStage.setScene(scene);
        MainApp.primaryStage.setHeight(700);
    }
}