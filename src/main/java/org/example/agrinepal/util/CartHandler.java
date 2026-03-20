package org.example.agrinepal.util;

import java.io.*;
import java.util.*;

public class CartHandler {

    private static final String CART_FILE = "cart.txt";
    private static final String PURCHASES_FILE = "purchases.txt";

    public static class CartItem {
        public String buyerUsername;
        public String cropName;
        public double price;

        public CartItem(String buyerUsername, String cropName, double price) {
            this.buyerUsername = buyerUsername;
            this.cropName = cropName;
            this.price = price;
        }

        public String toFileString() {
            return buyerUsername + "|" + cropName + "|" + price;
        }

        public static CartItem fromFileString(String line) {
            String[] parts = line.split("\\|");
            if (parts.length != 3) return null;
            try {
                return new CartItem(parts[0], parts[1], Double.parseDouble(parts[2]));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    public static void initializeFiles() {
        for (String path : new String[]{CART_FILE, PURCHASES_FILE}) {
            File f = new File(path);
            if (!f.exists()) {
                try { f.createNewFile(); }
                catch (IOException e) { System.err.println("Could not create " + path); }
            }
        }
    }

    public static List<CartItem> loadCart(String buyerUsername) {
        List<CartItem> items = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(CART_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    CartItem item = CartItem.fromFileString(line);
                    if (item != null && item.buyerUsername.equals(buyerUsername))
                        items.add(item);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading cart: " + e.getMessage());
        }
        return items;
    }

    public static void addToCart(CartItem item) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CART_FILE, true))) {
            writer.write(item.toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Error adding to cart: " + e.getMessage());
        }
    }

    public static void purchaseCart(String buyerUsername) {
        List<CartItem> allCart = new ArrayList<>();
        List<CartItem> buyerItems = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(CART_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    CartItem item = CartItem.fromFileString(line);
                    if (item != null) {
                        if (item.buyerUsername.equals(buyerUsername))
                            buyerItems.add(item);
                        else
                            allCart.add(item);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading cart: " + e.getMessage());
        }

        // Rewrite cart without buyer's items
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(CART_FILE, false))) {
            for (CartItem item : allCart) {
                writer.write(item.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error rewriting cart: " + e.getMessage());
        }

        // Save to purchases
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PURCHASES_FILE, true))) {
            for (CartItem item : buyerItems) {
                writer.write(item.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving purchases: " + e.getMessage());
        }
    }

    public static double getCartTotal(String buyerUsername) {
        return loadCart(buyerUsername).stream()
                .mapToDouble(i -> i.price)
                .sum();
    }
}