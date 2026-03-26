package com.slackclone.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class PasswordUtil {

    private static final int WORK_FACTOR = 12;

    /**
     * Hashes a plaintext password using BCrypt with a cost of 12.
     * @param plainTextPassword The user's plaintext password.
     * @return The BCrypt hashed string.
     */
    public static String hashPassword(String plainTextPassword) {
        return BCrypt.withDefaults().hashToString(WORK_FACTOR, plainTextPassword.toCharArray());
    }

    /**
     * Verifies a plaintext password against a hashed one.
     * @param plainTextPassword The user's input password.
     * @param hashedPassword The stored hash from the database. 
     * @return True if passwords match, false otherwise.
     */
    public static boolean verifyPassword(String plainTextPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainTextPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}

