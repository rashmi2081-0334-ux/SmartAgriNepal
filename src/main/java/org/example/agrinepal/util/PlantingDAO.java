package org.example.agrinepal.util;

import java.io.*;
import java.util.*;

/**
 * DAO for planting records.
 * Format: farmerUsername|fullName|district|plotId|crop|month|date
 */
public class PlantingDAO implements GenericDAO<String[]> {

    private static final String FILE_PATH = "plantings.txt";

    @Override
    public void save(String[] entry) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(String.join("|", entry));
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[PlantingDAO] Error saving record: " + e.getMessage());
        }
    }

    @Override
    public List<String[]> loadAll() {
        List<String[]> records = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return records;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 7) records.add(parts);
                }
            }
        } catch (IOException e) {
            System.err.println("[PlantingDAO] Error loading records: " + e.getMessage());
        }
        return records;
    }

    @Override
    public void update(List<String[]> list) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (String[] entry : list) {
                writer.write(String.join("|", entry));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[PlantingDAO] Error updating records: " + e.getMessage());
        }
    }

    public void initializeFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            try { file.createNewFile(); }
            catch (IOException e) {
                System.err.println("[PlantingDAO] Error creating file: " + e.getMessage());
            }
        }
    }
}