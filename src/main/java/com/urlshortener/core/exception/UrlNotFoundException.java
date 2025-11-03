package com.urlshortener.core.exception;

/**
 * сключение, выбрасываемое когда короткая ссылка не найдена в системе
 * или пользователь не имеет к ней доступа
 */
public class UrlNotFoundException extends RuntimeException {
    public UrlNotFoundException(String message) {
        super(message);
    }
    
    public UrlNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}