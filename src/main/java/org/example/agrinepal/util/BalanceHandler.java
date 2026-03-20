package org.example.agrinepal.util;

/**
 * Thin wrapper — delegates to BalanceDAO.
 */
public class BalanceHandler {

    private static final BalanceDAO balanceDAO = new BalanceDAO();

    public static void initializeFile()                          { balanceDAO.initializeFile(); }
    public static double getBalance(String username)             { return balanceDAO.getBalance(username); }
    public static void setBalance(String username, double bal)   { balanceDAO.setBalance(username, bal); }
    public static void deductBalance(String username, double amt){ balanceDAO.deduct(username, amt); }
    public static boolean hasSufficientBalance(String u, double amt) {
        return balanceDAO.hasSufficientBalance(u, amt);
    }
}