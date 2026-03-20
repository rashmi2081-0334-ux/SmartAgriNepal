package org.example.agrinepal.util;

import org.example.agrinepal.model.User;
import java.util.List;

/**
 * Thin wrapper — delegates to UserDAO.
 * Keeps all existing UI calls working unchanged.
 */
public class FileHandler {

    private static final UserDAO userDAO = new UserDAO();

    public static final List<String> ALLOWED_ADMINS =
            List.of("admin", "superadmin", "agrinepal_admin");

    public static void initializeFile()              { userDAO.initializeWithAdmin(); }
    public static List<User> loadAllUsers()          { return userDAO.loadAll(); }
    public static void saveUser(User user)           { userDAO.save(user); }
    public static boolean usernameExists(String u)   { return userDAO.usernameExists(u); }
    public static User authenticate(String u, String p) { return userDAO.authenticate(u, p); }
    public static List<User> getPendingFarmers()     { return userDAO.getPendingFarmers(); }
    public static void approveUser(String username)  { userDAO.approveUser(username); }
    public static void rejectUser(String username)   { userDAO.rejectUser(username); }
}