package org.example.agrinepal.util;

import java.io.*;
import java.util.*;

/**
 * DAO for Crop prices.
 * Format: cropName|price
 */
public class CropDAO implements GenericDAO<String[]> {

    private static final String FILE_PATH = "crops.txt";

    private static final Map<String, Double> DEFAULT_PRICES = new LinkedHashMap<>();
    static {
        DEFAULT_PRICES.put("Rice",    45.0);
        DEFAULT_PRICES.put("Wheat",   38.0);
        DEFAULT_PRICES.put("Maize",   30.0);
        DEFAULT_PRICES.put("Mustard", 55.0);
    }

    @Override
    public void save(String[] entry) {
        // entry[0] = cropName, entry[1] = price
        Map<String, Double> prices = loadPrices();
        prices.put(entry[0], Double.parseDouble(entry[1]));
        rewrite(prices);
    }

    @Override
    public List<String[]> loadAll() {
        List<String[]> entries = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return entries;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 2) entries.add(parts);
                }
            }
        } catch (IOException e) {
            System.err.println("[CropDAO] Error loading crops: " + e.getMessage());
        }
        return entries;
    }

    @Override
    public void update(List<String[]> entries) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (String[] entry : entries) {
                writer.write(entry[0] + "|" + entry[1]);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[CropDAO] Error updating crops: " + e.getMessage());
        }
    }

    // ── Extra methods ─────────────────────────────────────────────────────────

    public Map<String, Double> loadPrices() {
        Map<String, Double> prices = new LinkedHashMap<>();
        for (String[] entry : loadAll()) {
            try { prices.put(entry[0], Double.parseDouble(entry[1])); }
            catch (NumberFormatException ignored) {}
        }
        return prices;
    }

    public void savePrice(String cropName, double price) {
        save(new String[]{cropName, String.valueOf(price)});
    }

    private void rewrite(Map<String, Double> prices) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (Map.Entry<String, Double> e : prices.entrySet()) {
                writer.write(e.getKey() + "|" + e.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[CropDAO] Error rewriting crops: " + e.getMessage());
        }
    }

    public void initializeFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            DEFAULT_PRICES.forEach((k, v) -> {
                try (BufferedWriter w = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
                    w.write(k + "|" + v);
                    w.newLine();
                } catch (IOException e) {
                    System.err.println("[CropDAO] Error seeding crops: " + e.getMessage());
                }
            });
        }
    }
}