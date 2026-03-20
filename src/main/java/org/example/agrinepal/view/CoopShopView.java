package org.example.agrinepal.view;

import org.example.agrinepal.model.CartItem;
import org.example.agrinepal.model.User;
import org.example.agrinepal.util.BalanceHandler;
import org.example.agrinepal.util.CartManager;
import org.example.agrinepal.util.ShopHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CoopShopView {

    public static VBox build(User user) {
        CartManager cart = new CartManager();

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label title = new Label("🏪  Cooperative Shop — Crops & Seeds");
        title.getStyleClass().add("form-title");
        Label subtitle = new Label("Add items to cart, then checkout selected items.");
        subtitle.getStyleClass().add("dashboard-sub");

        // ── Balance card ──────────────────────────────────────────────────────
        Label balanceLabel = new Label();
        balanceLabel.getStyleClass().add("balance-label");
        refreshBalance(balanceLabel, user.getUsername());

        HBox balanceBox = new HBox(12);
        balanceBox.getStyleClass().add("balance-card");
        balanceBox.setPadding(new Insets(14, 20, 14, 20));
        balanceBox.setAlignment(Pos.CENTER_LEFT);
        balanceBox.setMaxWidth(360);
        Label walletIcon = new Label("💰");
        walletIcon.getStyleClass().add("weather-icon");
        VBox balInfo = new VBox(3);
        Label balTitle = new Label("Your Wallet Balance");
        balTitle.getStyleClass().add("weather-city");
        balInfo.getChildren().addAll(balTitle, balanceLabel);
        balanceBox.getChildren().addAll(walletIcon, balInfo);

        // ── Message label ─────────────────────────────────────────────────────
        Label msgLabel = new Label();
        msgLabel.setWrapText(true);
        msgLabel.setVisible(false);

        // ── Cart section ──────────────────────────────────────────────────────
        Label cartTitle = new Label("🛒  Your Cart");
        cartTitle.getStyleClass().add("card-title");

        // Cart table
        TableView<CartItem> cartTable = new TableView<>();
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        cartTable.getStyleClass().add("users-table");
        cartTable.setPrefHeight(200);
        cartTable.setPlaceholder(new Label("Cart is empty — add items below."));

        // Checkbox column for selection
        TableColumn<CartItem, Boolean> selectCol = new TableColumn<>("✔");
        selectCol.setMaxWidth(40);
        selectCol.setMinWidth(40);
        List<String> selectedItems = new ArrayList<>();

        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox cb = new CheckBox();
            {
                cb.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    if (cb.isSelected()) {
                        selectedItems.add(item.getItemName());
                    } else {
                        selectedItems.remove(item.getItemName());
                    }
                });
            }
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                CartItem ci = getTableView().getItems().get(getIndex());
                cb.setSelected(selectedItems.contains(ci.getItemName()));
                setGraphic(cb);
            }
        });

        TableColumn<CartItem, String> nameCol = strCol("Item", ci -> ci.getItemName());
        TableColumn<CartItem, String> qtyCol  = strCol("Qty",  ci -> String.valueOf(ci.getQuantity()));
        TableColumn<CartItem, String> priceCol = strCol("Price/Unit", ci -> "Rs. " + ci.getPricePerUnit());
        TableColumn<CartItem, String> totalCol = strCol("Total", ci -> "Rs. " + String.format("%.2f", ci.getTotalPrice()));

        cartTable.getColumns().addAll(selectCol, nameCol, qtyCol, priceCol, totalCol);

        Label totalLabel = new Label("Cart Total: Rs. 0.00");
        totalLabel.getStyleClass().add("card-title");

        // Refresh cart helper
        Runnable[] refreshCart = new Runnable[1];
        refreshCart[0] = () -> {
            cartTable.getItems().setAll(cart.getItems());
            totalLabel.setText("Cart Total: Rs. " + String.format("%.2f", cart.getTotal()));
            // Clean up selected items that were removed
            selectedItems.retainAll(
                    cart.getItems().stream().map(CartItem::getItemName).toList()
            );
        };

        // ── Cart buttons ──────────────────────────────────────────────────────
        HBox cartBtnRow = new HBox(10);

        Button removeBtn = new Button("🗑  Remove Selected");
        removeBtn.getStyleClass().add("reject-btn");
        removeBtn.setOnAction(e -> {
            if (selectedItems.isEmpty()) {
                showMsg(msgLabel, "⚠  Select items to remove.", false);
                return;
            }
            cart.removeSelected(new ArrayList<>(selectedItems));
            selectedItems.clear();
            refreshCart[0].run();
            showMsg(msgLabel, "🗑  Selected items removed from cart.", true);
        });

        Button clearBtn = new Button("✕  Clear Cart");
        clearBtn.getStyleClass().add("reject-btn");
        clearBtn.setOnAction(e -> {
            cart.clear();
            selectedItems.clear();
            refreshCart[0].run();
            showMsg(msgLabel, "🗑  Cart cleared.", true);
        });

        Button checkoutBtn = new Button("✅  Checkout Selected");
        checkoutBtn.getStyleClass().add("primary-btn");
        checkoutBtn.setOnAction(e -> {
            if (selectedItems.isEmpty()) {
                showMsg(msgLabel, "⚠  Please select items to checkout.", false);
                return;
            }

            List<CartItem> selected = cart.getSelected(new ArrayList<>(selectedItems));
            double total = cart.getTotalForSelected(new ArrayList<>(selectedItems));

            if (!BalanceHandler.hasSufficientBalance(user.getUsername(), total)) {
                double bal = BalanceHandler.getBalance(user.getUsername());
                showMsg(msgLabel, "⚠  Insufficient balance! Need Rs. "
                        + String.format("%.2f", total) + " but have Rs. "
                        + String.format("%.2f", bal) + ".", false);
                return;
            }

            // Deduct and remove
            BalanceHandler.deductBalance(user.getUsername(), total);
            cart.removeSelected(new ArrayList<>(selectedItems));
            selectedItems.clear();
            refreshBalance(balanceLabel, user.getUsername());
            refreshCart[0].run();

            // Generate receipt
            String receiptPath = generateReceipt(user, selected, total);
            showReceiptDialog(user, selected, total);
            showMsg(msgLabel, "✅  Purchase successful! Receipt saved: " + receiptPath, true);
        });

        cartBtnRow.getChildren().addAll(removeBtn, clearBtn, checkoutBtn);

        VBox cartSection = new VBox(10);
        cartSection.getStyleClass().add("dashboard-card");
        cartSection.setPadding(new Insets(16));
        cartSection.setMaxWidth(700);
        cartSection.getChildren().addAll(cartTable, totalLabel, cartBtnRow);

        // ── Shop items ────────────────────────────────────────────────────────
        Label itemsTitle = new Label("Available Items");
        itemsTitle.getStyleClass().add("card-title");

        VBox itemsList = new VBox(10);

        for (ShopHandler.ShopItem item : ShopHandler.getShopItems()) {
            HBox row = new HBox(14);
            row.getStyleClass().add("shop-item-card");
            row.setPadding(new Insets(14, 16, 14, 16));
            row.setAlignment(Pos.CENTER_LEFT);

            Label emojiLbl = new Label(item.emoji);
            emojiLbl.getStyleClass().add("shop-emoji");

            VBox info = new VBox(3);
            Label nameLbl  = new Label(item.name);
            nameLbl.getStyleClass().add("shop-item-name");
            Label priceLbl = new Label("Rs. " + item.pricePerUnit + " / " + item.unit);
            priceLbl.getStyleClass().add("shop-item-price");
            info.getChildren().addAll(nameLbl, priceLbl);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            TextField qtyField = new TextField("1");
            qtyField.getStyleClass().add("qty-field");
            qtyField.setPrefWidth(60);

            Label unitLbl = new Label(item.unit);
            unitLbl.getStyleClass().add("hint-label");

            Button addBtn = new Button("+ Add to Cart");
            addBtn.getStyleClass().add("buy-btn");
            addBtn.setOnAction(e -> {
                try {
                    int qty = Integer.parseInt(qtyField.getText().trim());
                    if (qty <= 0) {
                        showMsg(msgLabel, "⚠  Quantity must be at least 1.", false);
                        return;
                    }
                    cart.addItem(item.name, qty, item.pricePerUnit);
                    refreshCart[0].run();
                    showMsg(msgLabel, "🛒  " + item.name + " added to cart!", true);
                    qtyField.setText("1");
                } catch (NumberFormatException ex) {
                    showMsg(msgLabel, "⚠  Enter a valid quantity.", false);
                }
            });

            row.getChildren().addAll(emojiLbl, info, spacer, qtyField, unitLbl, addBtn);
            itemsList.getChildren().add(row);
        }

        content.getChildren().addAll(
                title, subtitle, balanceBox, msgLabel,
                cartTitle, cartSection,
                itemsTitle, itemsList
        );

        return content;
    }

    // ── Receipt dialog ────────────────────────────────────────────────────────
    private static void showReceiptDialog(User user, List<CartItem> items, double total) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Purchase Receipt");
        alert.setHeaderText("✅  Purchase Successful!");

        StringBuilder sb = new StringBuilder();
        sb.append("Customer  : ").append(user.getFullName()).append("\n");
        sb.append("Phone     : ").append(user.getPhone()).append("\n");
        sb.append("District  : ").append(user.getDistrict()).append("\n");
        sb.append("Date      : ").append(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append("\n");
        sb.append("─────────────────────────────────\n");
        sb.append(String.format("%-20s %5s %10s\n", "Item", "Qty", "Total"));
        sb.append("─────────────────────────────────\n");
        for (CartItem item : items) {
            sb.append(String.format("%-20s %5d %10.2f\n",
                    item.getItemName(), item.getQuantity(), item.getTotalPrice()));
        }
        sb.append("─────────────────────────────────\n");
        sb.append(String.format("%-20s %16.2f\n", "TOTAL (Rs.)", total));

        alert.setContentText(sb.toString());
        alert.showAndWait();
    }

    // ── Receipt file ──────────────────────────────────────────────────────────
    private static String generateReceipt(User user, List<CartItem> items, double total) {
        String fileName = "receipt_" + user.getUsername() + ".txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName, true))) {
            writer.write("==================================================="); writer.newLine();
            writer.write("       AGRINEPAL COOPERATIVE SHOP RECEIPT");          writer.newLine();
            writer.write("==================================================="); writer.newLine();
            writer.write("Date      : " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("MMMM dd, yyyy HH:mm")));   writer.newLine();
            writer.write("Customer  : " + user.getFullName());                  writer.newLine();
            writer.write("Username  : " + user.getUsername());                  writer.newLine();
            writer.write("Phone     : " + user.getPhone());                     writer.newLine();
            writer.write("District  : " + user.getDistrict());                  writer.newLine();
            writer.write("---------------------------------------------------"); writer.newLine();
            writer.write(String.format("%-22s %5s %8s %10s",
                    "Item", "Qty", "Price", "Total"));                              writer.newLine();
            writer.write("---------------------------------------------------"); writer.newLine();
            for (CartItem item : items) {
                writer.write(String.format("%-22s %5d %8.2f %10.2f",
                        item.getItemName(), item.getQuantity(),
                        item.getPricePerUnit(), item.getTotalPrice()));              writer.newLine();
            }
            writer.write("---------------------------------------------------"); writer.newLine();
            writer.write(String.format("%-22s %24.2f", "TOTAL (Rs.)", total));  writer.newLine();
            writer.write("==================================================="); writer.newLine();
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error generating receipt: " + e.getMessage());
        }

        return fileName;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static void refreshBalance(Label label, String username) {
        label.setText("Rs. " + String.format("%.2f",
                BalanceHandler.getBalance(username)));
    }

    private static void showMsg(Label label, String text, boolean success) {
        label.setText(text);
        label.getStyleClass().setAll(success ? "success-label" : "error-label");
        label.setVisible(true);
    }

    private static TableColumn<CartItem, String> strCol(
            String name, java.util.function.Function<CartItem, String> getter) {
        TableColumn<CartItem, String> col = new TableColumn<>(name);
        col.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        getter.apply(data.getValue())));
        return col;
    }
}