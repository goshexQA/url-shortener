package com.urlshortener.unit;

import com.urlshortener.infrastructure.util.UrlValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit тесты для валидатора URL
 */
class UrlValidatorTest {

    @Test
    void testValidUrls() {
        assertAll(
            () -> assertTrue(UrlValidator.isValidUrl("https://www.example.com")),
            () -> assertTrue(UrlValidator.isValidUrl("http://example.com")),
            () -> assertTrue(UrlValidator.isValidUrl("https://sub.domain.example.com/path?query=param")),
            () -> assertTrue(UrlValidator.isValidUrl("http://localhost:8080"))
        );
    }

    @Test
    void testInvalidUrls() {
        assertAll(
            () -> assertFalse(UrlValidator.isValidUrl("invalid-url")),
            () -> assertFalse(UrlValidator.isValidUrl("ftp://example.com")),
            () -> assertFalse(UrlValidator.isValidUrl("")),
            () -> assertFalse(UrlValidator.isValidUrl(null)),
            () -> assertFalse(UrlValidator.isValidUrl("javascript:alert('xss')"))
        );
    }

    @Test
    void testValidateUrl_ThrowsExceptionForInvalidUrls() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validateUrl("invalid-url")),
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validateUrl("")),
            () -> assertThrows(IllegalArgumentException.class, 
                () -> UrlValidator.validateUrl(null))
        );
    }
}