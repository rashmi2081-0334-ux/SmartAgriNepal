package org.example.agrinepal.view;

import org.example.agrinepal.MainApp;
import org.example.agrinepal.model.User;
import org.example.agrinepal.util.CropHandler;
import org.example.agrinepal.util.PlotHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;

public class FarmerDashboard {

    private final User user;
    private BorderPane root;

    public FarmerDashboard(User user) {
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
                buildPlotsTab(),
                buildAdvisoryTab(),
                buildShopTab()
        );
        root.setCenter(tabPane);
    }
    private Tab buildShopTab() {
        Tab tab = new Tab("🏪  Coop Shop");
        ScrollPane scroll = new ScrollPane(CoopShopView.build(user));
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        tab.setContent(scroll);
        return tab;
    }
    private Tab buildAdvisoryTab() {
        Tab tab = new Tab("🌿  Crop Advisory");
        ScrollPane scroll = new ScrollPane(CropAdvisory.build(user));
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        tab.setContent(scroll);
        return tab;
    }

    private HBox buildNavbar() {
        HBox navbar = new HBox();
        navbar.getStyleClass().add("navbar");
        navbar.setPadding(new Insets(14, 30, 14, 30));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setSpacing(12);

        Label navLogo = new Label("🌾 AgriNepal — Farmer Portal");
        navLogo.getStyleClass().add("nav-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("🌾  " + user.getFullName());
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

        Label sub = new Label("Logged in as Farmer · " + user.getDistrict() + " District");
        sub.getStyleClass().add("dashboard-sub");

        VBox weather = WeatherWidget.build(user.getDistrict());

        // Quick info
        long plotCount = PlotHandler.getPlotsForFarmer(user.getUsername()).size();
        VBox infoCard = new VBox(10);
        infoCard.getStyleClass().add("dashboard-card");
        infoCard.setPadding(new Insets(20));
        infoCard.setMaxWidth(500);

        Label infoTitle = new Label("📋  Your Summary");
        infoTitle.getStyleClass().add("card-title");
        Label plotInfo = new Label("🌱  Assigned Plots: " + plotCount);
        plotInfo.getStyleClass().add("info-value");
        Label districtInfo = new Label("📍  District: " + user.getDistrict());
        districtInfo.getStyleClass().add("info-value");

        infoCard.getChildren().addAll(infoTitle, plotInfo, districtInfo);
        content.getChildren().addAll(welcome, sub, weather, infoCard);
        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    // ── Tab 2: My Plots ───────────────────────────────────────────────────────
    private Tab buildPlotsTab() {
        Tab tab = new Tab("🌱  My Plots");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Your Assigned Plots");
        title.getStyleClass().add("form-title");

        List<PlotHandler.Plot> plots = PlotHandler.getPlotsForFarmer(user.getUsername());

        if (plots.isEmpty()) {
            Label noPlots = new Label("No plots assigned yet. Contact your admin.");
            noPlots.getStyleClass().add("dashboard-sub");
            content.getChildren().addAll(title, noPlots);
        } else {
            for (PlotHandler.Plot plot : plots) {
                HBox card = new HBox(20);
                card.getStyleClass().add("plot-card");
                card.setPadding(new Insets(16));
                card.setAlignment(Pos.CENTER_LEFT);

                Label idLbl   = new Label("🌱  " + plot.plotId);
                idLbl.getStyleClass().add("card-title");
                Label sizeLbl = new Label("Size: " + plot.size);
                sizeLbl.getStyleClass().add("info-value");

                card.getChildren().addAll(idLbl, sizeLbl);
                content.getChildren().add(card);
            }
            content.getChildren().add(0, title);
        }

        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    // ── Tab 3: Plant Crop ─────────────────────────────────────────────────────
    private Tab buildPlantTab() {
        Tab tab = new Tab("🌾  Plant Crop");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));
        content.setMaxWidth(500);

        Label title = new Label("Select Crop to Plant");
        title.getStyleClass().add("form-title");

        ComboBox<String> cropBox = new ComboBox<>();
        cropBox.getItems().addAll("Rice", "Wheat", "Maize", "Mustard");
        cropBox.setPromptText("Select Crop");
        cropBox.setMaxWidth(Double.MAX_VALUE);
        cropBox.getStyleClass().add("form-combo");

        ComboBox<String> quarterBox = new ComboBox<>();
        quarterBox.getItems().addAll("Q1", "Q2", "Q3", "Q4");
        quarterBox.setPromptText("Select Quarter");
        quarterBox.setMaxWidth(Double.MAX_VALUE);
        quarterBox.getStyleClass().add("form-combo");

        // Season hint
        Label seasonHint = new Label("Q1/Q4 → Wheat, Mustard  ·  Q2/Q3 → Rice, Maize");
        seasonHint.getStyleClass().add("hint-label");

        Label warningLabel = new Label();
        warningLabel.setWrapText(true);
        warningLabel.setVisible(false);

        Button plantBtn = new Button("🌱  Plant Crop");
        plantBtn.getStyleClass().add("primary-btn");
        plantBtn.setMaxWidth(Double.MAX_VALUE);

        plantBtn.setOnAction(e -> {
            String crop    = cropBox.getValue();
            String quarter = quarterBox.getValue();

            if (crop == null || quarter == null) {
                warningLabel.setText("⚠  Please select both crop and quarter.");
                warningLabel.getStyleClass().setAll("error-label");
                warningLabel.setVisible(true);
                return;
            }

            if (!CropHandler.isSuitableForQuarter(crop, quarter)) {
                warningLabel.setText("⛔  " + crop + " is NOT suitable for " + quarter
                        + "!\nSuitable quarters: " + CropHandler.CROP_SEASONS.get(crop));
                warningLabel.getStyleClass().setAll("error-label");
                warningLabel.setVisible(true);
            } else {
                warningLabel.setText("✅  " + crop + " planted successfully for " + quarter + "!");
                warningLabel.getStyleClass().setAll("success-label");
                warningLabel.setVisible(true);
            }
        });

        content.getChildren().addAll(title,
                labeled("Crop", cropBox),
                labeled("Quarter", quarterBox),
                seasonHint, warningLabel, plantBtn);

        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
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