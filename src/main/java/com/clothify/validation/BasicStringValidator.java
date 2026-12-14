package com.clothify.validation;

/**
 * ============================================================================
 * Phase 1: Basic validation logic in Java (string handling)
 * String inspection, trimming, null-safety, regex pattern checks
 * 
 * Candidate Name : GOVIND KUMAR
 * Candidate Reg. No.: 26MCAD17
 * Copyright (c) 2026 GOVIND KUMAR. All rights reserved.
 * ============================================================================
 */
public class BasicStringValidator {

    /**
     * Checks if a string is null, empty or only whitespace.
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Validates username:
     * - Not blank
     * - Length between 3 and 20 characters
     * - Alphanumeric with underscore only
     */
    public static boolean validateUsername(String username) {
        if (isBlank(username)) {
            return false;
        }
        String trimmed = username.trim();
        if (trimmed.length() < 3 || trimmed.length() > 20) {
            return false;
        }
        return trimmed.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * Validates password:
     * - Not blank
     * - Minimum 6 characters
     */
    public static boolean validatePassword(String password) {
        if (isBlank(password)) {
            return false;
        }
        return password.trim().length() >= 6;
    }

    /**
     * Validates email using Java String methods:
     * - Contains '@'
     * - Contains '.' after '@'
     * - Not ending in '.' or starting with '@'
     */
    public static boolean validateEmail(String email) {
        if (isBlank(email)) {
            return false;
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');

        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < trimmed.length() - 1;
    }

    /**
     * Validates Indian phone number (10 digits, optional +91 prefix)
     */
    public static boolean validatePhone(String phone) {
        if (isBlank(phone)) {
            return true; // Optional field
        }
        String cleaned = phone.replaceAll("[\\s\\-\\(\\)]", "");
        if (cleaned.startsWith("+91")) {
            cleaned = cleaned.substring(3);
        }
        return cleaned.matches("^[6-9]\\d{9}$");
    }
}
