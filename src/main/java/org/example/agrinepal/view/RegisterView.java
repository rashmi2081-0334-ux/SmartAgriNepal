package org.example.agrinepal.view;

import org.example.agrinepal.controller.RegisterController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class RegisterView {

    private final RegisterController controller = new RegisterController();
    private BorderPane root;

    public RegisterView() {
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("root-pane");

        VBox leftPanel = new VBox(20);
        leftPanel.getStyleClass().add("left-panel");
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPrefWidth(300);
        leftPanel.setPadding(new Insets(50, 30, 50, 30));

        Label logo = new Label("🌱");
        logo.getStyleClass().add("logo-emoji");

        Label title = new Label("Join\nAgriNepal");
        title.getStyleClass().add("app-name");
        title.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Label sub = new Label("Create your cooperative\naccount today");
        sub.getStyleClass().add("tagline");
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Separator sep = new Separator();
        sep.setPrefWidth(100);
        sep.getStyleClass().add("panel-sep");

        Label roles = new Label("Roles Available:\n🌾 Farmer\n🛒 Buyer");
        roles.getStyleClass().add("district-label");
        roles.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        leftPanel.getChildren().addAll(logo, title, sub, sep, roles);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("form-scroll");

        VBox formPanel = new VBox(14);
        formPanel.getStyleClass().add("form-panel");
        formPanel.setPadding(new Insets(40, 55, 40, 55));

        Label formTitle = new Label("Create Account");
        formTitle.getStyleClass().add("form-title");

        Label formSub = new Label("Fill in your details to register");
        formSub.getStyleClass().add("form-subtitle");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(14);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        TextField fullNameField = styledField("🧑  Full Name");
        grid.add(labelledField("Full Name *", fullNameField), 0, 0, 2, 1);

        TextField usernameField = styledField("👤  Username");
        TextField emailField    = styledField("📧  Email Address");
        grid.add(labelledField("Username *", usernameField), 0, 1);
        grid.add(labelledField("Email *", emailField), 1, 1);

        PasswordField passwordField  = styledPassword("🔒  Password");
        PasswordField confirmPwField = styledPassword("🔒  Confirm Password");
        grid.add(labelledField("Password *", passwordField), 0, 2);
        grid.add(labelledField("Confirm Password *", confirmPwField), 1, 2);

        Label pwHint = new Label("Min 8 chars · uppercase · lowercase · number · special char");
        pwHint.getStyleClass().add("hint-label");
        grid.add(pwHint, 0, 3, 2, 1);

        TextField phoneField = styledField("📱  10-digit phone");
        TextField ageField   = styledField("🎂  Age");
        grid.add(labelledField("Phone Number *", phoneField), 0, 4);
        grid.add(labelledField("Age *", ageField), 1, 4);

        ComboBox<String> districtBox = new ComboBox<>();
        districtBox.getItems().addAll(
                "Saptari","Siraha","Dhanusha","Mahottari",
                "Sarlahi","Rautahat","Bara","Parsa"
        );
        districtBox.setPromptText("Select District");
        districtBox.setMaxWidth(Double.MAX_VALUE);
        districtBox.getStyleClass().add("form-combo");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Farmer", "Buyer");
        roleBox.setPromptText("Select Role");
        roleBox.setMaxWidth(Double.MAX_VALUE);
        roleBox.getStyleClass().add("form-combo");

        grid.add(labelledField("District *", districtBox), 0, 5);
        grid.add(labelledField("Role *", roleBox), 1, 5);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        Label successLabel = new Label();
        successLabel.getStyleClass().add("success-label");
        successLabel.setVisible(false);

        Button registerBtn = new Button("Create Account  →");
        registerBtn.getStyleClass().add("primary-btn");
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        HBox backBox = new HBox(6);
        backBox.setAlignment(Pos.CENTER);
        Label alreadyLbl = new Label("Already have an account?");
        alreadyLbl.getStyleClass().add("link-text");
        Hyperlink loginLink = new Hyperlink("Sign in here");
        loginLink.getStyleClass().add("hyperlink-btn");
        backBox.getChildren().addAll(alreadyLbl, loginLink);

        formPanel.getChildren().addAll(
                formTitle, formSub, grid,
                errorLabel, successLabel,
                registerBtn, backBox
        );

        scrollPane.setContent(formPanel);

        registerBtn.setOnAction(e -> {
            errorLabel.setVisible(false);
            successLabel.setVisible(false);

            String error = controller.handleRegister(
                    fullNameField.getText(),
                    usernameField.getText(),
                    passwordField.getText(),
                    confirmPwField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    ageField.getText(),
                    districtBox.getValue(),
                    roleBox.getValue()
            );

            if (error != null) {
                errorLabel.setText("⚠  " + error);
                errorLabel.setVisible(true);
            } else {
                successLabel.setText("✅  Account created! You can now sign in.");
                successLabel.setVisible(true);
                clearForm(fullNameField, usernameField, passwordField,
                        confirmPwField, emailField, phoneField, ageField,
                        districtBox, roleBox);
            }
        });

        loginLink.setOnAction(e -> controller.goToLogin());

        root.setLeft(leftPanel);
        root.setCenter(scrollPane);
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    private PasswordField styledPassword(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.getStyleClass().add("form-field");
        return pf;
    }

    private VBox labelledField(String labelText, Control field) {
        VBox box = new VBox(5);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        field.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().addAll(lbl, field);
        return box;
    }

    private void clearForm(TextField fullName, TextField username,
                           PasswordField pw, PasswordField cpw,
                           TextField email, TextField phone, TextField age,
                           ComboBox<String> district, ComboBox<String> role) {
        fullName.clear(); username.clear(); pw.clear(); cpw.clear();
        email.clear(); phone.clear(); age.clear();
        district.setValue(null); role.setValue(null);
    }

    public BorderPane getView() { return root; }
}