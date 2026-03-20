package org.example.agrinepal.util;

import org.example.agrinepal.model.CartItem;

import java.util.ArrayList;
import java.util.List;

/**
 * In-memory cart manager per user session.
 */
public class CartManager {

    private final List<CartItem> items = new ArrayList<>();

    public void addItem(String name, int qty, double price) {
        // If item already exists, increase quantity
        for (CartItem item : items) {
            if (item.getItemName().equals(name)) {
                item.setQuantity(item.getQuantity() + qty);
                return;
            }
        }
        items.add(new CartItem(name, qty, price));
    }

    public void removeItem(String name) {
        items.removeIf(i -> i.getItemName().equals(name));
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public double getTotal() {
        return items.stream().mapToDouble(CartItem::getTotalPrice).sum();
    }

    public double getTotalForSelected(List<String> selectedNames) {
        return items.stream()
                .filter(i -> selectedNames.contains(i.getItemName()))
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    public List<CartItem> getSelected(List<String> selectedNames) {
        return items.stream()
                .filter(i -> selectedNames.contains(i.getItemName()))
                .toList();
    }

    public void removeSelected(List<String> selectedNames) {
        items.removeIf(i -> selectedNames.contains(i.getItemName()));
    }
}