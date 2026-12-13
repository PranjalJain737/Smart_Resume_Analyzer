package org.example.utilities;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {

    // Generate password hash
    public static String hashPassword(String password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = generateHash(password, salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    // Check password during login
    public static boolean verifyPassword(
            String password, String savedPassword) throws Exception {
        String[] parts = savedPassword.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] oldHash = Base64.getDecoder().decode(parts[1]);
        byte[] newHash = generateHash(password, salt);
        return java.security.MessageDigest.isEqual(oldHash, newHash);
    }

    // Common hashing logic
    private static byte[] generateHash(String password, byte[] salt)
            throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] hash = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return hash;
    }
}
