package com.splitease.app.utils;

import android.util.Patterns;

/**
 * Utility class for input validation
 */
public class ValidationUtils {

    /**
     * Validates email address format
     * @param email Email to validate
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Validates mobile number format (10 digits)
     * @param mobile Mobile number to validate
     * @return true if valid mobile format
     */
    public static boolean isValidMobile(String mobile) {
        if (mobile == null) return false;
        
        // Remove any non-digit characters
        String cleanMobile = mobile.replaceAll("[^\\d]", "");
        
        // Check if it's exactly 10 digits
        return cleanMobile.length() == 10 && cleanMobile.matches("\\d{10}");
    }

    /**
     * Validates password strength
     * @param password Password to validate
     * @return true if password meets minimum requirements
     */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Validates username format
     * @param username Username to validate
     * @return true if valid username
     */
    public static boolean isValidUsername(String username) {
        if (username == null) return false;
        
        // Username should be 3-20 characters, alphanumeric and underscore only
        return username.length() >= 3 && username.length() <= 20 
                && username.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Validates OTP format
     * @param otp OTP to validate
     * @return true if valid OTP format
     */
    public static boolean isValidOtp(String otp) {
        return otp != null && otp.length() == 6 && otp.matches("\\d{6}");
    }

    /**
     * Validates amount format
     * @param amount Amount to validate
     * @return true if valid amount
     */
    public static boolean isValidAmount(String amount) {
        if (amount == null || amount.trim().isEmpty()) return false;
        
        try {
            double value = Double.parseDouble(amount);
            return value > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
