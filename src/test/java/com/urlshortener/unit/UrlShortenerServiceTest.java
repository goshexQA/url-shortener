package com.urlshortener.unit;

import com.urlshortener.core.service.UrlShortenerService;
import com.urlshortener.core.service.UserService;
import com.urlshortener.core.repository.UrlRepository;
import com.urlshortener.core.repository.UserRepository;
import com.urlshortener.infrastructure.config.AppConfig;
import com.urlshortener.core.exception.UrlExpiredException;
import com.urlshortener.core.exception.UrlNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit тесты для сервиса сокращения URL
 * роверяют основные сценарии работы системы
 */
class UrlShortenerServiceTest {
    private UrlShortenerService urlService;
    private UserService userService;
    private UUID userId1;
    private UUID userId2;

    @BeforeEach
    void setUp() {
        AppConfig config = new AppConfig();
        UrlRepository urlRepository = new UrlRepository();
        UserRepository userRepository = new UserRepository();
        userService = new UserService(userRepository);
        urlService = new UrlShortenerService(urlRepository, userService, config);
        
        userId1 = UUID.randomUUID();
        userId2 = UUID.randomUUID();
    }

    @Test
    void testCreateShortUrl_ValidUrl_ReturnsShortUrl() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        
        assertNotNull(shortUrl);
        assertTrue(shortUrl.startsWith("clck.ru/"));
        assertEquals(23, shortUrl.length()); // clck.ru/ + 8 символов
    }

    @Test
    void testCreateShortUrl_UniqueUrlsForDifferentUsers() {
        String originalUrl = "https://www.example.com";
        
        String shortUrl1 = urlService.createShortUrl(originalUrl, userId1);
        String shortUrl2 = urlService.createShortUrl(originalUrl, userId2);
        
        assertNotEquals(shortUrl1, shortUrl2, "Different users should get different short URLs for the same original URL");
    }

    @Test
    void testGetOriginalUrl_ValidShortCode_ReturnsOriginalUrl() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        String retrievedUrl = urlService.getOriginalUrl(shortCode, userId1);
        
        assertEquals(originalUrl, retrievedUrl);
    }

    @Test
    void testGetOriginalUrl_WrongUser_ThrowsException() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId2);
        });
    }

    @Test
    void testClickLimit_ExceedLimit_ThrowsException() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // Update to small limit for testing
        urlService.updateClickLimit(shortCode, userId1, 2);
        
        // First click - should work
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        
        // Second click - should work
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        
        // Third click - should fail
        assertThrows(UrlExpiredException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId1);
        });
    }

    @Test
    void testUserIsolation_UserCannotAccessOthersUrls() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId2);
        });
    }

    @Test
    void testInvalidUrl_ThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.createShortUrl("invalid-url", userId1);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.createShortUrl("ftp://example.com", userId1);
        });
    }

    @Test
    void testDeleteUrl_ValidShortCode_DeletesSuccessfully() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // Verify URL exists
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        
        // Delete URL
        assertDoesNotThrow(() -> urlService.deleteUrl(shortCode, userId1));
        
        // Verify URL no longer exists
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId1);
        });
    }

    @Test
    void testUrlStats_ReturnsCorrectInformation() {
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        String stats = urlService.getUrlStats(shortCode, userId1);
        
        assertTrue(stats.contains(shortUrl));
        assertTrue(stats.contains(originalUrl));
        assertTrue(stats.contains("Clicks: 0/100"));
        assertTrue(stats.contains("Status: Active"));
    }
}