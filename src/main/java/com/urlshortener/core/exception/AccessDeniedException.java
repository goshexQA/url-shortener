package com.urlshortener.core.exception;

/**
 * сключение, выбрасываемое при попытке доступа к ссылке другого пользователя
 * или выполнении операций без соответствующих прав
 */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
    
    public AccessDeniedException(String message, Throwable cause) {
        super(message, cause);
    }
}