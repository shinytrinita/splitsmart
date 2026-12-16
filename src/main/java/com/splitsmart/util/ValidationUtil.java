package com.splitsmart.util;

public class ValidationUtil {

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    public static boolean isValidEmail(String email) {
        return email != null &&
            email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("[6-9][0-9]{9}");
    }

    public static boolean isValidPassword(String password) {
        return password != null &&
            password.length() >= 8 &&
            password.length() <= 128 &&
            password.matches(".*[A-Z].*") &&
            password.matches(".*[a-z].*") &&
            password.matches(".*[0-9].*") &&
            password.matches(".*[^A-Za-z0-9\\s].*");
    }
}
