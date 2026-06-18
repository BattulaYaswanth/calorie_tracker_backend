package org.yaswanth.calorie_tracker_backend.utils;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class OtpGenerator {
    // DRBG is highly recommended for production compliance (e.g., NIST SP 800-90Ar1)
    private static final SecureRandom SECURE_RANDOM;
    private static final int OTP_LENGTH = 6;
    private static final int DEF_BOUND = (int) Math.pow(10, OTP_LENGTH); // 1,000,000
    private static final int DEF_FLOOR = (int) Math.pow(10, OTP_LENGTH - 1); // 100,000
    static {
        SecureRandom instance;
        try {
            // Using DRBG for strong security strength
            instance = SecureRandom.getInstance("DRBG");
        } catch (NoSuchAlgorithmException e) {
            // Fallback to default strong instance if DRBG isn't supported by the JVM provider
            instance = new SecureRandom();
        }
        SECURE_RANDOM = instance;
    }

    private OtpGenerator() {
        // Prevent instantiation
    }

    /**
     * Generates a secure, random 6-digit OTP string.
     * Guaranteed to be exactly 6 digits (padded with leading zeros if necessary).
     */
    public static String generateSecureOtp() {
        // Generate a random number between 0 and 999,999
        int number = SECURE_RANDOM.nextInt(DEF_BOUND);
        return String.format("%0" + OTP_LENGTH + "d", number);
    }

    /**
     * Alternative: Generates a strictly 6-digit integer (100000 to 999999).
     * Eliminates the need for leading zeros.
     */
    public static int generateSecureIntOtp() {
        return DEF_FLOOR + SECURE_RANDOM.nextInt(DEF_BOUND - DEF_FLOOR);
    }
}
