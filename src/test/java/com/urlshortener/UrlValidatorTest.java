package com.urlshortener;

import com.urlshortener.util.UrlValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для валидатора URL
 */
class UrlValidatorTest {

    @Test
    void testValidUrls() {
        assertAll(
            () -> assertTrue(UrlValidator.isValid("https://www.example.com")),
            () -> assertTrue(UrlValidator.isValid("http://example.com")),
            () -> assertTrue(UrlValidator.isValid("https://sub.domain.example.com/path")),
            () -> assertTrue(UrlValidator.isValid("http://localhost:8080"))
        );
    }

    @Test
    void testInvalidUrls() {
        assertAll(
            () -> assertFalse(UrlValidator.isValid("invalid-url")),
            () -> assertFalse(UrlValidator.isValid("ftp://example.com")),
            () -> assertFalse(UrlValidator.isValid("")),
            () -> assertFalse(UrlValidator.isValid(null)),
            () -> assertFalse(UrlValidator.isValid("javascript:alert('xss')"))
        );
    }

    @Test
    void testValidateUrl_ThrowsExceptionForInvalidUrls() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validate("invalid-url")),
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validate("")),
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validate(null))
        );
    }
}