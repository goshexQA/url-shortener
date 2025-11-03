package com.urlshortener.util;

public class UrlValidator {
    public static void validate(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be empty");
        }
        
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }
        
        if (url.length() > 2000) {
            throw new IllegalArgumentException("URL is too long");
        }
    }
    
    public static boolean isValid(String url) {
        try {
            validate(url);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}