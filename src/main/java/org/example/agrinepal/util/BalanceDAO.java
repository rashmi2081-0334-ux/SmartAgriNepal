package org.example.agrinepal.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for user balances.
 * Format: username|balance
 */
public class BalanceDAO implements GenericDAO<String[]> {

    private static final String FILE_PATH    = "balances.txt";
    private static final double DEFAULT_BALANCE = 5000.0;

    @Override
    public void save(String[] entry) {
        // entry[0] = username, entry[1] = balance
        List<String[]> all = loadAll();
        boolean found = false;
        for (String[] e : all) {
            if (e[0].equals(entry[0])) {
                e[1] = entry[1];
                found = true;
                break;
            }
        }
        if (!found) all.add(entry);
        update(all);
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
            System.err.println("[BalanceDAO] Error loading balances: " + e.getMessage());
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
            System.err.println("[BalanceDAO] Error updating balances: " + e.getMessage());
        }
    }

    // ── Extra methods ─────────────────────────────────────────────────────────

    public double getBalance(String username) {
        return loadAll().stream()
                .filter(e -> e[0].equals(username))
                .mapToDouble(e -> {
                    try { return Double.parseDouble(e[1]); }
                    catch (NumberFormatException ex) { return DEFAULT_BALANCE; }
                })
                .findFirst()
                .orElse(DEFAULT_BALANCE);
    }

    public void setBalance(String username, double balance) {
        save(new String[]{username, String.valueOf(balance)});
    }

    public void deduct(String username, double amount) {
        setBalance(username, getBalance(username) - amount);
    }

    public boolean hasSufficientBalance(String username, double amount) {
        return getBalance(username) >= amount;
    }

    public void initializeFile() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            try { file.createNewFile(); }
            catch (IOException e) {
                System.err.println("[BalanceDAO] Error creating file: " + e.getMessage());
            }
        }
    }
}