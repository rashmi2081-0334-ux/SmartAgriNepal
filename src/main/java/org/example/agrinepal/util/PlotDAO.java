package org.example.agrinepal.util;

import org.example.agrinepal.util.PlotHandler.Plot;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for Plot model.
 * Format: district|plotId|size|farmerUsername
 */
public class PlotDAO implements GenericDAO<Plot> {

    private static final String FILE_PATH = "plots.txt";

    @Override
    public void save(Plot plot) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(plot.toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[PlotDAO] Error saving plot: " + e.getMessage());
        }
    }

    @Override
    public List<Plot> loadAll() {
        List<Plot> plots = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return plots;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    Plot p = Plot.fromFileString(line);
                    if (p != null) plots.add(p);
                }
            }
        } catch (IOException e) {
            System.err.println("[PlotDAO] Error loading plots: " + e.getMessage());
        }
        return plots;
    }

    @Override
    public void update(List<Plot> plots) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (Plot p : plots) {
                writer.write(p.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[PlotDAO] Error updating plots: " + e.getMessage());
        }
    }

    // ── Extra query methods ───────────────────────────────────────────────────

    public boolean plotIdExists(String plotId) {
        return loadAll().stream()
                .anyMatch(p -> p.plotId.equalsIgnoreCase(plotId));
    }

    public List<Plot> getByFarmer(String farmerUsername) {
        return loadAll().stream()
                .filter(p -> p.farmerUsername.equalsIgnoreCase(farmerUsername))
                .toList();
    }

    public void initializeFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            try { file.createNewFile(); }
            catch (IOException e) {
                System.err.println("[PlotDAO] Error creating file: " + e.getMessage());
            }
        }
    }
}