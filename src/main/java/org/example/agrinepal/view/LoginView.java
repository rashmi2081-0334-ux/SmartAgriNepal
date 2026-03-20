package org.example.agrinepal.view;

import org.example.agrinepal.controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class LoginView {

    private final LoginController controller = new LoginController();
    private BorderPane root;

    public LoginView() {
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("root-pane");

        // ── Left Panel ────────────────────────────────────────────────────────
        VBox leftPanel = new VBox(24);
        leftPanel.getStyleClass().add("left-panel");
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(360);
        leftPanel.setPadding(new Insets(50, 40, 50, 40));

        // White card with crops + name
        VBox logoCard = new VBox(10);
        logoCard.getStyleClass().add("logo-card");
        logoCard.setAlignment(Pos.CENTER);
        logoCard.setMaxWidth(240);

        Label logo = new Label("🌾  🌽  🌿");
        logo.getStyleClass().add("logo-emoji");

        Separator cardSep = new Separator();
        cardSep.setStyle("-fx-background-color: #D4E0C4;");
        cardSep.setPrefWidth(160);

        Label appName = new Label("AgriNepal");
        appName.getStyleClass().add("app-name");

        logoCard.getChildren().addAll(logo, cardSep, appName);

        // Tagline below card
        Label tagline = new Label("Smart Cooperative\nManagement System");
        tagline.getStyleClass().add("tagline");
        tagline.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Separator sep = new Separator();
        sep.getStyleClass().add("panel-sep");
        sep.setPrefWidth(180);

        Label districtLabel = new Label(
                "Serving:\nSaptari • Siraha • Dhanusha\nMahottari • Sarlahi • Rautahat\nBara • Parsa"
        );
        districtLabel.getStyleClass().add("district-label");
        districtLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        leftPanel.getChildren().addAll(logoCard, tagline, sep, districtLabel);

        // ── Right Panel ───────────────────────────────────────────────────────
        VBox rightPanel = new VBox(18);
        rightPanel.getStyleClass().add("form-panel");
        rightPanel.setAlignment(Pos.CENTER);
        rightPanel.setPadding(new Insets(60, 60, 60, 60));

        Label welcomeBack = new Label("Welcome Back");
        welcomeBack.getStyleClass().add("form-title");

        Label subtitle = new Label("Sign in to your cooperative account");
        subtitle.getStyleClass().add("form-subtitle");

        VBox usernameBox = new VBox(6);
        Label userLbl = new Label("Username");
        userLbl.getStyleClass().add("field-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.getStyleClass().add("form-field");
        usernameBox.getChildren().addAll(userLbl, usernameField);

        VBox passwordBox = new VBox(6);
        Label passLbl = new Label("Password");
        passLbl.getStyleClass().add("field-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("form-field");
        passwordBox.getChildren().addAll(passLbl, passwordField);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        Button loginBtn = new Button("Sign In  →");
        loginBtn.getStyleClass().add("primary-btn");
        loginBtn.setMaxWidth(Double.MAX_VALUE);

        HBox divider = new HBox(10);
        divider.setAlignment(Pos.CENTER);
        Separator l = new Separator(); l.setPrefWidth(80);
        Separator r = new Separator(); r.setPrefWidth(80);
        Label orLabel = new Label("OR");
        orLabel.getStyleClass().add("or-label");
        divider.getChildren().addAll(l, orLabel, r);

        HBox registerBox = new HBox(6);
        registerBox.setAlignment(Pos.CENTER);
        Label noAccount = new Label("Don't have an account?");
        noAccount.getStyleClass().add("link-text");
        Hyperlink registerLink = new Hyperlink("Register here");
        registerLink.getStyleClass().add("hyperlink-btn");
        registerBox.getChildren().addAll(noAccount, registerLink);

        rightPanel.getChildren().addAll(
                welcomeBack, subtitle,
                usernameBox, passwordBox,
                errorLabel, loginBtn,
                divider, registerBox
        );

        loginBtn.setOnAction(e -> {
            errorLabel.setVisible(false);
            String error = controller.handleLogin(
                    usernameField.getText(),
                    passwordField.getText()
            );
            if (error != null) {
                errorLabel.setText("⚠  " + error);
                errorLabel.setVisible(true);
            }
        });

        passwordField.setOnAction(e -> loginBtn.fire());
        registerLink.setOnAction(e -> controller.goToRegister());

        root.setLeft(leftPanel);
        root.setCenter(rightPanel);
    }

    public BorderPane getView() { return root; }
}