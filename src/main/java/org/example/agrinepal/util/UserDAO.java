package org.example.agrinepal.util;

import org.example.agrinepal.model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for User model.
 * Handles all file read/write for users.txt
 * Format: fullName|username|password|email|phone|age|district|role|status
 */
public class UserDAO implements GenericDAO<User> {

    private static final String FILE_PATH = "users.txt";

    @Override
    public void save(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, true))) {
            writer.write(user.toFileString());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("[UserDAO] Error saving user: " + e.getMessage());
        }
    }

    @Override
    public List<User> loadAll() {
        List<User> users = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) return users;

        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    User u = User.fromFileString(line);
                    if (u != null) users.add(u);
                }
            }
        } catch (IOException e) {
            System.err.println("[UserDAO] Error loading users: " + e.getMessage());
        }
        return users;
    }

    @Override
    public void update(List<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH, false))) {
            for (User u : users) {
                writer.write(u.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[UserDAO] Error updating users: " + e.getMessage());
        }
    }

    // ── Extra query methods ───────────────────────────────────────────────────

    public boolean usernameExists(String username) {
        return loadAll().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(username));
    }

    public User authenticate(String username, String password) {
        return loadAll().stream()
                .filter(u -> u.getUsername().equals(username)
                        && u.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }

    public List<User> getByRole(String role) {
        return loadAll().stream()
                .filter(u -> u.getRole().equals(role))
                .toList();
    }

    public List<User> getPendingFarmers() {
        return loadAll().stream()
                .filter(u -> u.getRole().equals("Farmer")
                        && "pending".equals(u.getStatus()))
                .toList();
    }

    public void approveUser(String username) {
        List<User> users = loadAll();
        users.forEach(u -> {
            if (u.getUsername().equals(username)) u.setStatus("approved");
        });
        update(users);
    }

    public void rejectUser(String username) {
        List<User> users = loadAll().stream()
                .filter(u -> !u.getUsername().equals(username))
                .toList();
        update(users);
    }

    public void initializeWithAdmin() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            try {
                file.createNewFile();
                save(new User(
                        "System Administrator", "admin", "Admin@1234",
                        "admin@agrinepal.np", "9800000000", 30,
                        "Bara", "Admin", "approved"
                ));
            } catch (IOException e) {
                System.err.println("[UserDAO] Error initializing file: " + e.getMessage());
            }
        }
    }
}