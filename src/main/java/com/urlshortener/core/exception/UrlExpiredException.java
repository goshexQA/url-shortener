package com.urlshortener.core.exception;

/**
 * сключение, выбрасываемое при попытке доступа к просроченной ссылке
 * Ссылка считается просроченной при истечении TTL или достижении лимита переходов
 */
public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String message) {
        super(message);
    }
    
    public UrlExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}