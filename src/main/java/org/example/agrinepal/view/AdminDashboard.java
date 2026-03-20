package org.example.agrinepal.view;

import org.example.agrinepal.MainApp;
import org.example.agrinepal.model.User;
import org.example.agrinepal.util.CropHandler;
import org.example.agrinepal.util.FileHandler;
import org.example.agrinepal.util.PlotHandler;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.io.*;
import java.util.List;
import org.example.agrinepal.util.PlantingHandler;

import java.util.List;
import java.util.Map;

public class AdminDashboard {

    private final User user;
    private BorderPane root;

    public AdminDashboard(User user) {
        this.user = user;
        buildUI();
    }

    private void buildUI() {
        root = new BorderPane();
        root.getStyleClass().add("root-pane");
        root.setTop(buildNavbar());

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getStyleClass().add("dashboard-tabs");

        tabPane.getTabs().addAll(
                buildOverviewTab(),
                buildAddFarmerTab(),
                buildAssignPlotTab(),
                buildCropPricesTab(),
                buildUsersTab(),
                buildPendingFarmersTab(),
                buildPlantingRecordsTab()
        );

        root.setCenter(tabPane);
    }
    private Tab buildPlantingRecordsTab() {
        Tab tab = new Tab("🌱  Planting Records");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Active Planting Records");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("All confirmed plantings by farmers.");
        subtitle.getStyleClass().add("dashboard-sub");

        TableView<String[]> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("users-table");
        table.setPrefHeight(400);
        table.setPlaceholder(new Label("No planting records yet."));

        // Columns: farmerUsername|fullName|district|plotId|crop|month|date
        TableColumn<String[], String> colFarmer   = strCol("Farmer",   0);
        TableColumn<String[], String> colFullName = strCol("Full Name", 1);
        TableColumn<String[], String> colDistrict = strCol("District",  2);
        TableColumn<String[], String> colPlot     = strCol("Plot ID",   3);
        TableColumn<String[], String> colCrop     = strCol("Crop",      4);
        TableColumn<String[], String> colMonth    = strCol("Month",     5);
        TableColumn<String[], String> colDate     = strCol("Date",      6);

        table.getColumns().addAll(
                colFarmer, colFullName, colDistrict,
                colPlot, colCrop, colMonth, colDate
        );

        table.setItems(javafx.collections.FXCollections.observableArrayList(
                PlantingHandler.loadAllPlantings()
        ));

        Button refreshBtn = new Button("🔄  Refresh");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setOnAction(e -> table.setItems(
                javafx.collections.FXCollections.observableArrayList(
                        PlantingHandler.loadAllPlantings()
                )
        ));

        content.getChildren().addAll(title, subtitle, refreshBtn, table);
        tab.setContent(new ScrollPane(content) {{
            setFitToWidth(true);
            getStyleClass().add("form-scroll");
        }});
        return tab;
    }

    private TableColumn<String[], String> strCol(String name, int index) {
        TableColumn<String[], String> col = new TableColumn<>(name);
        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().length > index ? data.getValue()[index] : ""
                )
        );
        return col;
    }

    private HBox buildNavbar() {
        HBox navbar = new HBox();
        navbar.getStyleClass().add("navbar");
        navbar.setPadding(new Insets(14, 30, 14, 30));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setSpacing(12);

        Label navLogo = new Label("🌾 AgriNepal — Admin Panel");
        navLogo.getStyleClass().add("nav-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("🧑‍💼  " + user.getFullName());
        userLabel.getStyleClass().add("nav-user");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setOnAction(e -> logout());

        navbar.getChildren().addAll(navLogo, spacer, userLabel, logoutBtn);
        return navbar;
    }

    // ── Tab 1: Overview ───────────────────────────────────────────────────────
    private Tab buildOverviewTab() {
        Tab tab = new Tab("🏠  Overview");
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label welcome = new Label("Welcome, " + user.getFullName() + "! 👋");
        welcome.getStyleClass().add("dashboard-welcome");
        Label sub = new Label("You are logged in as Admin · " + user.getDistrict() + " District");
        sub.getStyleClass().add("dashboard-sub");

        VBox weather = WeatherWidget.build(user.getDistrict());

        HBox stats = new HBox(16);
        long farmers = FileHandler.loadAllUsers().stream().filter(u -> u.getRole().equals("Farmer")).count();
        long buyers  = FileHandler.loadAllUsers().stream().filter(u -> u.getRole().equals("Buyer")).count();
        long plots   = PlotHandler.loadAllPlots().size();
        long crops   = CropHandler.loadCropPrices().size();
        long pending = FileHandler.getPendingFarmers().size();

        stats.getChildren().addAll(
                statCard("👨‍🌾 Farmers",  String.valueOf(farmers)),
                statCard("🛒 Buyers",   String.valueOf(buyers)),
                statCard("🌱 Plots",    String.valueOf(plots)),
                statCard("🌾 Crops",    String.valueOf(crops)),
                statCard("⏳ Pending",  String.valueOf(pending))
        );

        content.getChildren().addAll(welcome, sub, weather, stats);
        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    private VBox statCard(String label, String value) {
        VBox card = new VBox(6);
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(18));
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(140);
        Label val = new Label(value);
        val.getStyleClass().add("stat-value");
        Label lbl = new Label(label);
        lbl.getStyleClass().add("stat-label");
        card.getChildren().addAll(val, lbl);
        return card;
    }

    // ── Tab 2: Add Farmer ─────────────────────────────────────────────────────
    private Tab buildAddFarmerTab() {
        Tab tab = new Tab("👨‍🌾  Add Farmer");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setMaxWidth(500);

        Label title = new Label("Register a New Farmer");
        title.getStyleClass().add("form-title");

        TextField nameField     = field("Full Name");
        TextField usernameField = field("Username");
        PasswordField pwField   = new PasswordField();
        pwField.setPromptText("Password");
        pwField.getStyleClass().add("form-field");
        TextField emailField = field("Email");
        TextField phoneField = field("Phone");
        TextField ageField   = field("Age");

        ComboBox<String> districtBox = new ComboBox<>();
        districtBox.getItems().addAll("Saptari","Siraha","Dhanusha","Mahottari",
                "Sarlahi","Rautahat","Bara","Parsa");
        districtBox.setPromptText("Select District");
        districtBox.setMaxWidth(Double.MAX_VALUE);
        districtBox.getStyleClass().add("form-combo");

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);

        Button addBtn = new Button("Add Farmer  →");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setMaxWidth(Double.MAX_VALUE);

        addBtn.setOnAction(e -> {
            String name     = nameField.getText().trim();
            String uname    = usernameField.getText().trim();
            String pw       = pwField.getText();
            String email    = emailField.getText().trim();
            String phone    = phoneField.getText().trim();
            String age      = ageField.getText().trim();
            String district = districtBox.getValue();

            if (name.isEmpty() || uname.isEmpty() || pw.isEmpty() || email.isEmpty()
                    || phone.isEmpty() || age.isEmpty() || district == null) {
                msgLabel.setText("⚠  Please fill in all fields.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }
            if (FileHandler.usernameExists(uname)) {
                msgLabel.setText("⚠  Username already taken.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }
            try {
                int ageInt = Integer.parseInt(age);
                long count = FileHandler.loadAllUsers().stream()
                        .filter(u -> u.getRole().equals("Farmer")).count() + 1;
                String userId = "FARM-" + String.format("%03d", count);
                User newFarmer = new User(name, uname, pw, email, phone,
                        ageInt, district, "Farmer", "approved", userId);
                FileHandler.saveUser(newFarmer);
                msgLabel.setText("✅  Farmer \"" + name + "\" added successfully!");
                msgLabel.getStyleClass().setAll("success-label");
                msgLabel.setVisible(true);
                nameField.clear(); usernameField.clear(); pwField.clear();
                emailField.clear(); phoneField.clear(); ageField.clear();
                districtBox.setValue(null);
            } catch (NumberFormatException ex) {
                msgLabel.setText("⚠  Age must be a number.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
            }
        });

        content.getChildren().addAll(title,
                labeled("Full Name", nameField), labeled("Username", usernameField),
                labeled("Password", pwField), labeled("Email", emailField),
                labeled("Phone", phoneField), labeled("Age", ageField),
                labeled("District", districtBox), msgLabel, addBtn);

        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    // ── Tab 3: Assign Plot ────────────────────────────────────────────────────
    private Tab buildAssignPlotTab() {
        Tab tab = new Tab("🌱  Assign Plot");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setMaxWidth(500);

        Label title = new Label("Assign Plot to Farmer");
        title.getStyleClass().add("form-title");

        // Farmer dropdown
        ComboBox<String> farmerBox = new ComboBox<>();
        refreshFarmerBox(farmerBox);
        farmerBox.setPromptText("Select Farmer");
        farmerBox.setMaxWidth(Double.MAX_VALUE);
        farmerBox.getStyleClass().add("form-combo");

        // Auto-detected district label
        Label districtLabel = new Label("📍 District: —");
        districtLabel.getStyleClass().add("info-value");

        // Plot ID dropdown — updates based on farmer's district
        ComboBox<String> plotIdBox = new ComboBox<>();
        plotIdBox.setPromptText("Select Plot ID");
        plotIdBox.setMaxWidth(Double.MAX_VALUE);
        plotIdBox.getStyleClass().add("form-combo");
        plotIdBox.setDisable(true);

        // When farmer is selected, auto-detect district and load plots
        farmerBox.setOnAction(e -> {
            String selectedUsername = farmerBox.getValue();
            if (selectedUsername == null) return;

            // Find farmer's district from user list
            String farmerDistrict = FileHandler.loadAllUsers().stream()
                    .filter(u -> u.getUsername().equals(selectedUsername))
                    .map(u -> u.getDistrict())
                    .findFirst()
                    .orElse(null);

            if (farmerDistrict == null) {
                districtLabel.setText("📍 District: Unknown");
                plotIdBox.getItems().clear();
                plotIdBox.setDisable(true);
                return;
            }

            districtLabel.setText("📍 District: " + farmerDistrict);

            // Load available plots for that district
            List<String> available = PlotHandler.DISTRICT_PLOTS
                    .getOrDefault(farmerDistrict, List.of())
                    .stream()
                    .filter(pid -> !PlotHandler.plotIdExists(pid))
                    .toList();

            plotIdBox.getItems().clear();
            plotIdBox.getItems().addAll(available);
            plotIdBox.setDisable(available.isEmpty());
            plotIdBox.setPromptText(available.isEmpty()
                    ? "No plots available in " + farmerDistrict
                    : "Select Plot ID");
            plotIdBox.setValue(null);
        });

        TextField sizeField = field("Size (e.g. 2.5 Bigha)");

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);

        Button assignBtn = new Button("Assign Plot  →");
        assignBtn.getStyleClass().add("primary-btn");
        assignBtn.setMaxWidth(Double.MAX_VALUE);

        assignBtn.setOnAction(e -> {
            String farmer = farmerBox.getValue();
            String plotId = plotIdBox.getValue();
            String size   = sizeField.getText().trim();

            if (farmer == null || plotId == null || size.isEmpty()) {
                msgLabel.setText("⚠  Please fill all fields.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }
            if (PlotHandler.plotIdExists(plotId)) {
                msgLabel.setText("⚠  Plot ID already assigned.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }

            // Get farmer's district to save with plot
            String farmerDistrict = FileHandler.loadAllUsers().stream()
                    .filter(u -> u.getUsername().equals(farmer))
                    .map(u -> u.getDistrict())
                    .findFirst()
                    .orElse("Unknown");

            PlotHandler.savePlot(new PlotHandler.Plot(farmerDistrict, plotId, size, farmer));
            msgLabel.setText("✅  Plot " + plotId + " (" + farmerDistrict + ") assigned to " + farmer);
            msgLabel.getStyleClass().setAll("success-label");
            msgLabel.setVisible(true);

            farmerBox.setValue(null);
            plotIdBox.getItems().clear();
            plotIdBox.setDisable(true);
            plotIdBox.setPromptText("Select Plot ID");
            districtLabel.setText("📍 District: —");
            sizeField.clear();
            refreshFarmerBox(farmerBox);
        });

        content.getChildren().addAll(title,
                labeled("Farmer", farmerBox),
                districtLabel,
                labeled("Plot ID", plotIdBox),
                labeled("Size", sizeField),
                msgLabel, assignBtn);

        tab.setContent(new ScrollPane(content) {{
            setFitToWidth(true);
            getStyleClass().add("form-scroll");
        }});
        return tab;
    }

    private void refreshFarmerBox(ComboBox<String> box) {
        box.getItems().clear();
        FileHandler.loadAllUsers().stream()
                .filter(u -> u.getRole().equals("Farmer") && "approved".equals(u.getStatus()))
                .forEach(u -> box.getItems().add(u.getUsername()));
    }

    // ── Tab 4: Crop Prices ────────────────────────────────────────────────────
    private Tab buildCropPricesTab() {
        Tab tab = new Tab("💰  Crop Prices");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setMaxWidth(500);

        Label title = new Label("Set Crop Prices");
        title.getStyleClass().add("form-title");

        ComboBox<String> cropBox = new ComboBox<>();
        cropBox.getItems().addAll("Rice", "Wheat", "Maize", "Mustard");
        cropBox.setPromptText("Select Crop");
        cropBox.setMaxWidth(Double.MAX_VALUE);
        cropBox.getStyleClass().add("form-combo");

        TextField priceField = field("Price per Quintal (Rs.)");

        Label currentTitle = new Label("Current Prices:");
        currentTitle.getStyleClass().add("field-label");
        VBox priceList = new VBox(6);
        refreshPriceList(priceList);

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);

        Button setBtn = new Button("Set Price  →");
        setBtn.getStyleClass().add("primary-btn");
        setBtn.setMaxWidth(Double.MAX_VALUE);

        setBtn.setOnAction(e -> {
            String crop  = cropBox.getValue();
            String price = priceField.getText().trim();
            if (crop == null || price.isEmpty()) {
                msgLabel.setText("⚠  Select crop and enter price.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }
            try {
                double p = Double.parseDouble(price);
                CropHandler.saveCropPrice(crop, p);
                msgLabel.setText("✅  Price for " + crop + " set to Rs. " + p);
                msgLabel.getStyleClass().setAll("success-label");
                msgLabel.setVisible(true);
                priceField.clear();
                cropBox.setValue(null);
                refreshPriceList(priceList);
            } catch (NumberFormatException ex) {
                msgLabel.setText("⚠  Price must be a number.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
            }
        });

        content.getChildren().addAll(title,
                labeled("Crop", cropBox), labeled("Price (Rs.)", priceField),
                msgLabel, setBtn, currentTitle, priceList);

        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    private void refreshPriceList(VBox box) {
        box.getChildren().clear();
        for (Map.Entry<String, Double> entry : CropHandler.loadCropPrices().entrySet()) {
            Label lbl = new Label("🌾  " + entry.getKey() + "  →  Rs. " + entry.getValue() + " / Quintal");
            lbl.getStyleClass().add("info-value");
            box.getChildren().add(lbl);
        }
    }

    // ── Tab 5: All Users ──────────────────────────────────────────────────────
    private Tab buildUsersTab() {
        Tab tab = new Tab("👥  All Users");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Registered Users");
        title.getStyleClass().add("form-title");

        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("users-table");

        table.getColumns().addAll(
                col("Full Name",  u -> u.getFullName()),
                col("Username",   u -> u.getUsername()),
                col("Role",       u -> u.getRole()),
                col("District",   u -> u.getDistrict()),
                col("Email",      u -> u.getEmail()),
                col("Status",     u -> u.getStatus()),
                col("User ID", u -> u.getUserId() != null ? u.getUserId() : "—")
        );
        table.setItems(FXCollections.observableArrayList(FileHandler.loadAllUsers()));
        table.setPrefHeight(380);

        // ── Buttons row ───────────────────────────────────────────────────────────
        HBox btnRow = new HBox(12);

        Button refreshBtn = new Button("🔄  Refresh");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setOnAction(e ->
                table.setItems(FXCollections.observableArrayList(FileHandler.loadAllUsers())));

        Button exportBtn = new Button("📥  Export Farmers to CSV");
        exportBtn.getStyleClass().add("buy-btn");
        exportBtn.setOnAction(e -> exportFarmersToCSV());

        btnRow.getChildren().addAll(refreshBtn, exportBtn);
        table.getColumns().addAll(
                col("User ID",   u -> u.getUserId() != null ? u.getUserId() : "—"),
                col("Full Name", u -> u.getFullName()),
                col("Username",  u -> u.getUsername()),
                col("Role",      u -> u.getRole()),
                col("District",  u -> u.getDistrict()),
                col("Email",     u -> u.getEmail()),
                col("Status",    u -> u.getStatus())
        );

        content.getChildren().addAll(title, table, btnRow);
        tab.setContent(new ScrollPane(content) {{
            setFitToWidth(true);
            getStyleClass().add("form-scroll");
        }});
        return tab;
    }

    private void exportFarmersToCSV() {
        List<User> farmers = FileHandler.loadAllUsers().stream()
                .filter(u -> u.getRole().equals("Farmer"))
                .toList();

        String fileName = "farmers.csv";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, false))) {
            // Header
            writer.write("Name,Username,District,Email");
            writer.newLine();

            // Rows
            for (User u : farmers) {
                writer.write(
                        escapeCsv(u.getFullName()) + "," +
                                escapeCsv(u.getUsername()) + "," +
                                escapeCsv(u.getDistrict()) + "," +
                                escapeCsv(u.getEmail())
                );
                writer.newLine();
            }

            // Success alert
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export Successful");
            alert.setHeaderText(null);
            alert.setContentText("✅  Exported " + farmers.size()
                    + " farmer(s) to " + fileName + " in your project folder.");
            alert.showAndWait();

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Export Failed");
            alert.setHeaderText(null);
            alert.setContentText("❌  Could not export CSV: " + e.getMessage());
            alert.showAndWait();
        }
    }

    // Wraps values in quotes if they contain commas
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // ── Tab 6: Pending Farmers ────────────────────────────────────────────────
    private Tab buildPendingFarmersTab() {
        Tab tab = new Tab("⏳  Pending Farmers");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Farmers Awaiting Approval");
        title.getStyleClass().add("form-title");

        Label subtitle = new Label("Review and approve or reject pending farmer registrations.");
        subtitle.getStyleClass().add("dashboard-sub");

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setVisible(false);

        // ── Table ─────────────────────────────────────────────────────────────────
        TableView<User> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getStyleClass().add("users-table");
        table.setPrefHeight(350);
        table.setPlaceholder(new Label("No pending farmers right now 🎉"));

        table.getColumns().addAll(
                col("Full Name",  u -> u.getFullName()),
                col("Username",   u -> u.getUsername()),
                col("Email",      u -> u.getEmail()),
                col("Phone",      u -> u.getPhone()),
                col("District",   u -> u.getDistrict()),
                col("Role",       u -> u.getRole())
        );

        // Action column with Approve + Reject buttons
        TableColumn<User, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setMinWidth(180);
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button approveBtn = new Button("✅ Approve");
            private final Button rejectBtn  = new Button("❌ Reject");
            private final HBox box = new HBox(8, approveBtn, rejectBtn);

            {
                approveBtn.getStyleClass().add("primary-btn");
                rejectBtn.getStyleClass().add("reject-btn");
                box.setAlignment(Pos.CENTER);

                approveBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    FileHandler.approveUser(u.getUsername());
                    msgLabel.setText("✅  " + u.getFullName() + " has been approved.");
                    msgLabel.getStyleClass().setAll("success-label");
                    msgLabel.setVisible(true);
                    refreshTable(table);
                });

                rejectBtn.setOnAction(e -> {
                    User u = getTableView().getItems().get(getIndex());
                    FileHandler.rejectUser(u.getUsername());
                    msgLabel.setText("❌  " + u.getFullName() + " has been rejected and removed.");
                    msgLabel.getStyleClass().setAll("error-label");
                    msgLabel.setVisible(true);
                    refreshTable(table);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().add(actionCol);

        // Initial load
        refreshTable(table);

        Button refreshBtn = new Button("🔄  Refresh");
        refreshBtn.getStyleClass().add("primary-btn");
        refreshBtn.setOnAction(e -> {
            refreshTable(table);
            msgLabel.setVisible(false);
        });

        content.getChildren().addAll(title, subtitle, refreshBtn, msgLabel, table);
        tab.setContent(new ScrollPane(content) {{
            setFitToWidth(true);
            getStyleClass().add("form-scroll");
        }});
        return tab;
    }

    private void refreshTable(TableView<User> table) {
        table.setItems(FXCollections.observableArrayList(FileHandler.getPendingFarmers()));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private TableColumn<User, String> col(String name, java.util.function.Function<User, String> getter) {
        TableColumn<User, String> col = new TableColumn<>(name);
        col.setCellValueFactory(data -> new SimpleStringProperty(getter.apply(data.getValue())));
        return col;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add("form-field");
        return tf;
    }

    private VBox labeled(String labelText, Control control) {
        VBox box = new VBox(5);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("field-label");
        control.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().addAll(lbl, control);
        return box;
    }

    private void logout() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 900, 620);
        scene.getStylesheets().add(MainApp.class.getResource("/styles.css").toExternalForm());
        MainApp.primaryStage.setMaximized(false);
        MainApp.primaryStage.setScene(scene);
        MainApp.primaryStage.setWidth(900);
        MainApp.primaryStage.setHeight(620);
    }

    public BorderPane getView() { return root; }
}