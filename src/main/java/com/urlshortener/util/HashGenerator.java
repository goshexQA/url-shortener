package com.urlshortener.util;

import java.util.Base64;
import java.security.MessageDigest;

public class HashGenerator {
    private static final int CODE_LENGTH = 8;
    
    public static String generateShortCode(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            String base64 = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            return base64.substring(0, CODE_LENGTH);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate hash", e);
        }
    }
}