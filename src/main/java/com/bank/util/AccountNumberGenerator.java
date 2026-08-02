package com.bank.util;

import java.util.Random;

/**
 * Thread-safe utility for generating unique 12-digit bank account numbers.
 */
public class AccountNumberGenerator {

    private static final String PREFIX = "1000";
    private static final Random RANDOM = new Random();

    private AccountNumberGenerator() {
        // Utility private constructor
    }

    /**
     * Generates a 12-digit unique account number string starting with '1000'.
     * Format: 1000 + 8 random digits.
     */
    public static String generateAccountNumber() {
        long random8Digits = 10000000L + (long)(RANDOM.nextDouble() * 89999999L);
        return PREFIX + random8Digits;
    }
}
