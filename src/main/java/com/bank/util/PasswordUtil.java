package com.bank.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Security Utility class for hashing and verifying user passwords using SHA-256.
 */
public class PasswordUtil {

    private PasswordUtil() {
        // Private constructor for utility class
    }

    /**
     * Hashes a raw password string using SHA-256 algorithm.
     * 
     * @param password Raw text password
     * @return Hexadecimal representation of SHA-256 hash string
     */
    public static String hashPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty.");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encodedHash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password with SHA-256 algorithm", e);
        }
    }

    /**
     * Verifies whether a raw password matches a stored hash.
     * 
     * @param rawPassword Input raw password string
     * @param storedHash Stored hexadecimal hash string
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        String computedHash = hashPassword(rawPassword);
        return computedHash.equalsIgnoreCase(storedHash);
    }

    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
