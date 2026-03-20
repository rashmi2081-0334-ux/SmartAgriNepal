package org.example.agrinepal.util;

import java.util.*;

public class ShopHandler {

    public static class ShopItem {
        public String name;
        public double pricePerUnit;
        public String unit;
        public String emoji;

        public ShopItem(String name, double pricePerUnit, String unit, String emoji) {
            this.name = name;
            this.pricePerUnit = pricePerUnit;
            this.unit = unit;
            this.emoji = emoji;
        }
    }

    // Hardcoded shop items — seeds and supplies
    public static List<ShopItem> getShopItems() {
        List<ShopItem> items = new ArrayList<>();
        items.add(new ShopItem("Rice Seeds",      120.0, "kg",  "🌾"));
        items.add(new ShopItem("Wheat Seeds",      95.0, "kg",  "🌿"));
        items.add(new ShopItem("Maize Seeds",      80.0, "kg",  "🌽"));
        items.add(new ShopItem("Mustard Seeds",   110.0, "kg",  "🌻"));
        items.add(new ShopItem("Fertilizer (NPK)", 55.0, "bag", "🪣"));
        items.add(new ShopItem("Pesticide",        70.0, "L",   "🧴"));
        items.add(new ShopItem("Irrigation Pipe",  40.0, "m",   "🔧"));
        items.add(new ShopItem("Hand Trowel",     150.0, "pc",  "🛠"));
        return items;
    }
}