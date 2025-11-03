package com.urlshortener.infrastructure.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

/**
 * тилита для генерации коротких хэшей для создания уникальных кодов ссылок
 * спользует SHA-256 + Base64 кодирование для создания коротких уникальных идентификаторов
 */
public class HashGenerator {
    private static final int SHORT_CODE_LENGTH = 8;
    
    /**
     * енерирует короткий хэш на основе входной строки
     * @param input входная строка для хэширования
     * @return короткий уникальный код длиной 8 символов
     * @throws RuntimeException если алгоритм SHA-256 недоступен
     */
    public static String generateShortHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes());
            
            String base64 = Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
            return base64.substring(0, SHORT_CODE_LENGTH);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}