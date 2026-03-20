package org.example.agrinepal.view;

import org.example.agrinepal.MainApp;
import org.example.agrinepal.model.User;
import org.example.agrinepal.util.CartHandler;
import org.example.agrinepal.util.CropHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Map;

public class BuyerDashboard {

    private final User user;
    private BorderPane root;

    public BuyerDashboard(User user) {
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
                buildMarketTab(),
                buildCartTab(),
                buildShopTab()
        );

        root.setCenter(tabPane);
    }

    private HBox buildNavbar() {
        HBox navbar = new HBox();
        navbar.getStyleClass().add("navbar");
        navbar.setPadding(new Insets(14, 30, 14, 30));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setSpacing(12);

        Label navLogo = new Label("🌾 AgriNepal — Buyer Portal");
        navLogo.getStyleClass().add("nav-logo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label userLabel = new Label("🛒  " + user.getFullName());
        userLabel.getStyleClass().add("nav-user");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("logout-btn");
        logoutBtn.setOnAction(e -> logout());

        navbar.getChildren().addAll(navLogo, spacer, userLabel, logoutBtn);
        return navbar;
    }
    private Tab buildShopTab() {
        Tab tab = new Tab("🏪  Coop Shop");
        ScrollPane scroll = new ScrollPane(CoopShopView.build(user));
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("form-scroll");
        tab.setContent(scroll);
        return tab;
    }

    // ── Tab 1: Overview ───────────────────────────────────────────────────────
    private Tab buildOverviewTab() {
        Tab tab = new Tab("🏠  Overview");
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label welcome = new Label("Welcome, " + user.getFullName() + "! 👋");
        welcome.getStyleClass().add("dashboard-welcome");

        Label sub = new Label("Logged in as Buyer · " + user.getDistrict() + " District");
        sub.getStyleClass().add("dashboard-sub");

        VBox weather = WeatherWidget.build(user.getDistrict());

        VBox infoCard = new VBox(10);
        infoCard.getStyleClass().add("dashboard-card");
        infoCard.setPadding(new Insets(20));
        infoCard.setMaxWidth(500);

        Label infoTitle = new Label("🛒  Your Summary");
        infoTitle.getStyleClass().add("card-title");
        long cartCount = CartHandler.loadCart(user.getUsername()).size();
        double cartTotal = CartHandler.getCartTotal(user.getUsername());
        Label cartInfo = new Label("Items in cart: " + cartCount + "  ·  Total: Rs. " + String.format("%.1f", cartTotal));
        cartInfo.getStyleClass().add("info-value");

        infoCard.getChildren().addAll(infoTitle, cartInfo);
        content.getChildren().addAll(welcome, sub, weather, infoCard);
        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    // ── Tab 2: Market ─────────────────────────────────────────────────────────
    private Tab buildMarketTab() {
        Tab tab = new Tab("🌾  Market");
        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Available Crops");
        title.getStyleClass().add("form-title");

        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setVisible(false);

        Map<String, Double> prices = CropHandler.loadCropPrices();

        for (Map.Entry<String, Double> entry : prices.entrySet()) {
            HBox row = new HBox(16);
            row.getStyleClass().add("plot-card");
            row.setPadding(new Insets(14));
            row.setAlignment(Pos.CENTER_LEFT);

            Label cropLbl  = new Label("🌾  " + entry.getKey());
            cropLbl.getStyleClass().add("card-title");
            cropLbl.setPrefWidth(140);

            Label priceLbl = new Label("Rs. " + entry.getValue() + " / Quintal");
            priceLbl.getStyleClass().add("info-value");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button addBtn = new Button("+ Add to Cart");
            addBtn.getStyleClass().add("primary-btn");
            addBtn.setOnAction(e -> {
                CartHandler.addToCart(new CartHandler.CartItem(
                        user.getUsername(), entry.getKey(), entry.getValue()));
                msgLabel.setText("✅  " + entry.getKey() + " added to cart!");
                msgLabel.getStyleClass().setAll("success-label");
                msgLabel.setVisible(true);
            });

            row.getChildren().addAll(cropLbl, priceLbl, spacer, addBtn);
            content.getChildren().add(row);
        }

        content.getChildren().add(0, title);
        content.getChildren().add(msgLabel);

        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    // ── Tab 3: Cart ───────────────────────────────────────────────────────────
    private Tab buildCartTab() {
        Tab tab = new Tab("🛒  My Cart");

        VBox content = new VBox(16);
        content.setPadding(new Insets(30));

        Label title = new Label("Your Cart");
        title.getStyleClass().add("form-title");

        VBox cartBox = new VBox(10);
        Label totalLabel = new Label();
        totalLabel.getStyleClass().add("card-title");
        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setVisible(false);

        Button refreshBtn = new Button("🔄  Refresh Cart");
        refreshBtn.getStyleClass().add("primary-btn");

        Button purchaseBtn = new Button("✅  Purchase All");
        purchaseBtn.getStyleClass().add("primary-btn");
        purchaseBtn.setMaxWidth(Double.MAX_VALUE);

        Runnable refreshCart = () -> {
            cartBox.getChildren().clear();
            List<CartHandler.CartItem> items = CartHandler.loadCart(user.getUsername());
            if (items.isEmpty()) {
                Label empty = new Label("Your cart is empty.");
                empty.getStyleClass().add("dashboard-sub");
                cartBox.getChildren().add(empty);
            } else {
                for (CartHandler.CartItem item : items) {
                    HBox row = new HBox(16);
                    row.getStyleClass().add("plot-card");
                    row.setPadding(new Insets(12));
                    row.setAlignment(Pos.CENTER_LEFT);
                    Label cropLbl  = new Label("🌾  " + item.cropName);
                    cropLbl.getStyleClass().add("info-value");
                    cropLbl.setPrefWidth(160);
                    Label priceLbl = new Label("Rs. " + item.price);
                    priceLbl.getStyleClass().add("info-value");
                    row.getChildren().addAll(cropLbl, priceLbl);
                    cartBox.getChildren().add(row);
                }
            }
            double total = CartHandler.getCartTotal(user.getUsername());
            totalLabel.setText("Total: Rs. " + String.format("%.1f", total));
        };

        refreshCart.run();

        refreshBtn.setOnAction(e -> refreshCart.run());

        purchaseBtn.setOnAction(e -> {
            List<CartHandler.CartItem> items = CartHandler.loadCart(user.getUsername());
            if (items.isEmpty()) {
                msgLabel.setText("⚠  Your cart is empty.");
                msgLabel.getStyleClass().setAll("error-label");
                msgLabel.setVisible(true);
                return;
            }
            CartHandler.purchaseCart(user.getUsername());
            msgLabel.setText("✅  Purchase successful! Thank you.");
            msgLabel.getStyleClass().setAll("success-label");
            msgLabel.setVisible(true);
            refreshCart.run();
        });

        content.getChildren().addAll(title, refreshBtn, cartBox, totalLabel, msgLabel, purchaseBtn);
        tab.setContent(new ScrollPane(content) {{ setFitToWidth(true); getStyleClass().add("form-scroll"); }});
        return tab;
    }

    private void logout() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 900, 620);
        scene.getStylesheets().add(MainApp.class.getResource("/styles.css").toExternalForm());
        MainApp.primaryStage.setScene(scene);
        MainApp.primaryStage.setHeight(620);
    }

    public BorderPane getView() { return root; }
}