package org.example.agrinepal.controller;

import org.example.agrinepal.model.User;
import org.example.agrinepal.util.FileHandler;
import org.example.agrinepal.util.Validator;
import org.example.agrinepal.view.LoginView;
import org.example.agrinepal.MainApp;
import javafx.scene.Scene;

public class RegisterController {

    public String handleRegister(String fullName, String username, String password,
                                 String confirmPassword, String email, String phone,
                                 String ageStr, String district, String role) {

        if (Validator.isNullOrEmpty(fullName))        return "Full Name is required.";
        if (Validator.isNullOrEmpty(username))        return "Username is required.";
        if (Validator.isNullOrEmpty(password))        return "Password is required.";
        if (Validator.isNullOrEmpty(confirmPassword)) return "Please confirm your password.";
        if (Validator.isNullOrEmpty(email))           return "Email is required.";
        if (Validator.isNullOrEmpty(phone))           return "Phone number is required.";
        if (Validator.isNullOrEmpty(ageStr))          return "Age is required.";
        if (district == null || district.isEmpty())   return "Please select a district.";
        if (role == null || role.isEmpty())            return "Please select a role.";

        if (!password.equals(confirmPassword))
            return "Passwords do not match.";

        String pwError = Validator.validatePassword(password);
        if (pwError != null) return pwError;

        String emailError = Validator.validateEmail(email);
        if (emailError != null) return emailError;

        String phoneError = Validator.validatePhone(phone);
        if (phoneError != null) return phoneError;

        String ageError = Validator.validateAge(ageStr);
        if (ageError != null) return ageError;

        if (FileHandler.usernameExists(username.trim()))
            return "Username already taken. Please choose another.";

        // Farmers start as pending, everyone else approved
        String status = "Farmer".equals(role) ? "pending" : "approved";

        // Generate user ID
        String prefix = switch (role) {
            case "Farmer" -> "FARM";
            case "Buyer"  -> "BUYR";
            case "Admin"  -> "ADMN";
            default       -> "USER";
        };
        long count = FileHandler.loadAllUsers().stream()
                .filter(u -> u.getRole().equals(role))
                .count() + 1;
        String userId = prefix + "-" + String.format("%03d", count);

        User newUser = new User(
                fullName.trim(), username.trim(), password,
                email.trim(), phone.trim(),
                Integer.parseInt(ageStr.trim()), district, role, status, userId
        );
        FileHandler.saveUser(newUser);
        return null;

    } // ← this closing brace was missing!

    public void goToLogin() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 900, 620);
        scene.getStylesheets().add(
                MainApp.class.getResource("/styles.css").toExternalForm()
        );
        MainApp.primaryStage.setScene(scene);
    }
}