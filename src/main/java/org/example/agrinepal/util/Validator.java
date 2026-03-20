package org.example.agrinepal.util;

public class Validator {

    public static String validatePassword(String password) {
        if (password == null || password.length() < 8)
            return "Password must be at least 8 characters long.";
        if (!password.matches(".*[A-Z].*"))
            return "Password must contain at least one uppercase letter.";
        if (!password.matches(".*[a-z].*"))
            return "Password must contain at least one lowercase letter.";
        if (!password.matches(".*[0-9].*"))
            return "Password must contain at least one number.";
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))
            return "Password must contain at least one special character.";
        return null;
    }

    public static String validateEmail(String email) {
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            return "Please enter a valid email address.";
        return null;
    }

    public static String validatePhone(String phone) {
        if (phone == null || !phone.matches("^[0-9]{10}$"))
            return "Phone number must be exactly 10 digits.";
        return null;
    }

    public static String validateAge(String ageStr) {
        try {
            int age = Integer.parseInt(ageStr);
            if (age < 16 || age > 100)
                return "Age must be between 16 and 100.";
        } catch (NumberFormatException e) {
            return "Age must be a valid number.";
        }
        return null;
    }

    public static boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}