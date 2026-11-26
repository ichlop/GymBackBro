package com.example.service;

import java.util.regex.Pattern;

/**
 * SECURITY: Input Validation Service
 * Prevents SQL injection, XSS, and other input-based attacks
 */
public class InputValidationService {

    // Validation patterns
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(.+)$"
    );
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_-]{3,20}$"
    );
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[0-9+\\-()\\s]{9,15}$"
    );
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
            "('|\"|(--|;)|(/\\*|\\*/)|(\\b(OR|AND|UNION|SELECT|INSERT|UPDATE|DELETE|DROP|CREATE|ALTER)\\b))",
            Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
            "(<|>|\\(|\\)|javascript:|onerror=|onload=|onclick=)"
    );
    
    // Maximum lengths to prevent buffer overflow
    private static final int MAX_USERNAME_LENGTH = 50;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MAX_PASSWORD_LENGTH = 128;
    private static final int MAX_GENERIC_STRING_LENGTH = 500;

    /**
     * Validates email format and security
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty() || email.length() > MAX_EMAIL_LENGTH) {
            return false;
        }
        
        if (containsSQLInjectionPatterns(email) || containsXSSPatterns(email)) {
            return false;
        }
        
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates username format and security
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.isEmpty() || username.length() > MAX_USERNAME_LENGTH) {
            return false;
        }
        
        if (containsSQLInjectionPatterns(username) || containsXSSPatterns(username)) {
            return false;
        }
        
        return USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Validates password strength
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty() || password.length() < 8 || password.length() > MAX_PASSWORD_LENGTH) {
            return false;
        }
        
        // At least one uppercase, one lowercase, one digit, one special character
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};:'\",.<>?/\\\\|`~].*");
        
        return hasUppercase && hasLowercase && hasDigit && hasSpecial;
    }

    /**
     * Validates phone number format
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        
        if (containsSQLInjectionPatterns(phone) || containsXSSPatterns(phone)) {
            return false;
        }
        
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Generic string validation
     */
    public static boolean isValidString(String input, int maxLength) {
        if (input == null || input.isEmpty() || input.length() > maxLength) {
            return false;
        }
        
        return !containsSQLInjectionPatterns(input) && !containsXSSPatterns(input);
    }

    /**
     * Validates generic strings with default max length
     */
    public static boolean isValidString(String input) {
        return isValidString(input, MAX_GENERIC_STRING_LENGTH);
    }

    /**
     * Checks for SQL injection patterns
     */
    public static boolean containsSQLInjectionPatterns(String input) {
        if (input == null) {
            return false;
        }
        
        return SQL_INJECTION_PATTERN.matcher(input).find();
    }

    /**
     * Checks for XSS patterns
     */
    public static boolean containsXSSPatterns(String input) {
        if (input == null) {
            return false;
        }
        
        return XSS_PATTERN.matcher(input).find();
    }

    /**
     * Sanitizes user input
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        
        // Remove potentially dangerous characters
        return input
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;")
                .replace("&", "&amp;")
                .trim();
    }

    /**
     * Validates integer within range
     */
    public static boolean isValidInteger(Integer value, Integer min, Integer max) {
        return value != null && value >= min && value <= max;
    }

    /**
     * Validates positive integer
     */
    public static boolean isPositiveInteger(Integer value) {
        return value != null && value > 0;
    }

    /**
     * Validates non-negative integer
     */
    public static boolean isNonNegativeInteger(Integer value) {
        return value != null && value >= 0;
    }
}
