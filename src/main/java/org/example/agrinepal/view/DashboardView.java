package org.example.agrinepal.view;

import org.example.agrinepal.model.User;
import org.example.agrinepal.util.CropHandler;
import org.example.agrinepal.util.PlotHandler;
import org.example.agrinepal.util.CartHandler;
import javafx.scene.layout.BorderPane;

public class DashboardView {

    private final User user;
    private BorderPane root;

    public DashboardView(User user) {
        this.user = user;
        CropHandler.initializeFile();
        PlotHandler.initializeFile();
        CartHandler.initializeFiles();
        buildUI();
    }

    private void buildUI() {
        switch (user.getRole()) {
            case "Admin"  -> root = new AdminDashboard(user).getView();
            case "Farmer" -> root = new FarmerDashboard(user).getView();
            case "Buyer"  -> root = new BuyerDashboard(user).getView();
            default       -> root = new BorderPane();
        }
    }

    public BorderPane getView() { return root; }
}