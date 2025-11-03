package com.urlshortener.infrastructure.util;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * тилита для валидации URL-адресов
 * роверяет корректность формата URL и наличие обязательных протоколов
 */
public class UrlValidator {
    
    /**
     * алидирует URL-адрес
     * @param url URL для проверки
     * @throws IllegalArgumentException если URL имеет неверный формат
     */
    public static void validateUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("URL cannot be null or empty");
        }
        
        // роверка формата URL
        try {
            new URL(url);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid URL format: " + url, e);
        }
        
        // роверка протокола
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }
        
        // ополнительная проверка длины
        if (url.length() > 2048) {
            throw new IllegalArgumentException("URL is too long. Maximum length is 2048 characters");
        }
    }
    
    /**
     * роверяет, является ли строка валидным URL
     * @param url URL для проверки
     * @return true если URL валиден, false в противном случае
     */
    public static boolean isValidUrl(String url) {
        try {
            validateUrl(url);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}