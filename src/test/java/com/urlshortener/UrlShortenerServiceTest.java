package com.urlshortener;

import com.urlshortener.service.UrlShortenerService;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit тесты для UrlShortenerService
 * окрывают основные сценарии из Т
 */
class UrlShortenerServiceTest {
    private UrlShortenerService urlService;
    private UrlRepository urlRepository;
    private UserRepository userRepository;
    private UUID userId1;
    private UUID userId2;
    
    @BeforeEach
    void setUp() {
        urlRepository = new UrlRepository();
        userRepository = new UserRepository();
        urlService = new UrlShortenerService(
            urlRepository, userRepository,
            "clck.ru", 24, 100
        );
        
        userId1 = UUID.randomUUID();
        userId2 = UUID.randomUUID();
    }
    
    @Test
    void testCreateShortUrl_ValidUrl_ReturnsShortUrl() {
        // Given
        String originalUrl = "https://www.example.com";
        
        // When
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        
        // Then
        assertNotNull(shortUrl);
        assertTrue(shortUrl.startsWith("clck.ru/"));
        assertEquals(23, shortUrl.length()); // clck.ru/ + 8 символов
    }
    
    @Test
    void testCreateShortUrl_UniqueUrlsForDifferentUsers() {
        // Given
        String originalUrl = "https://www.example.com";
        
        // When
        String shortUrl1 = urlService.createShortUrl(originalUrl, userId1);
        String shortUrl2 = urlService.createShortUrl(originalUrl, userId2);
        
        // Then
        assertNotEquals(shortUrl1, shortUrl2, 
            "Different users should get different short URLs for the same original URL");
    }
    
    @Test
    void testGetOriginalUrl_ValidShortCode_ReturnsOriginalUrl() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When
        String retrievedUrl = urlService.getOriginalUrl(shortCode, userId1);
        
        // Then
        assertEquals(originalUrl, retrievedUrl);
    }
    
    @Test
    void testGetOriginalUrl_WrongUser_ThrowsException() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When & Then
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId2);
        });
    }
    
    @Test
    void testClickLimit_ExceedLimit_ThrowsException() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When - устанавливаем маленький лимит
        urlService.updateClickLimit(shortCode, userId1, 2);
        
        // Then - первые два клика работают
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        
        // Третий клик должен упасть
        assertThrows(UrlExpiredException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId1);
        });
    }
    
    @Test
    void testUpdateClickLimit_ValidLimit_UpdatesSuccessfully() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When
        urlService.updateClickLimit(shortCode, userId1, 50);
        
        // Then - можно получить URL без ошибок
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
    }
    
    @Test
    void testUpdateClickLimit_InvalidLimit_ThrowsException() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.updateClickLimit(shortCode, userId1, 0);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            urlService.updateClickLimit(shortCode, userId1, -5);
        });
    }
    
    @Test
    void testDeleteUrl_ValidShortCode_DeletesSuccessfully() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // Verify URL exists
        assertDoesNotThrow(() -> urlService.getOriginalUrl(shortCode, userId1));
        
        // When
        urlService.deleteUrl(shortCode, userId1);
        
        // Then
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.getOriginalUrl(shortCode, userId1);
        });
    }
    
    @Test
    void testDeleteUrl_NonExistentUrl_ThrowsException() {
        // When & Then
        assertThrows(UrlNotFoundException.class, () -> {
            urlService.deleteUrl("nonexistent", userId1);
        });
    }
    
    @Test
    void testGetUrlStats_ValidShortCode_ReturnsStatistics() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When
        String stats = urlService.getUrlStats(shortCode, userId1);
        
        // Then
        assertTrue(stats.contains(shortUrl));
        assertTrue(stats.contains(originalUrl));
        assertTrue(stats.contains("Clicks: 0/100"));
        assertTrue(stats.contains("Status: Active"));
    }
    
    @Test 
    void testIsUrlAccessible_ValidUrl_ReturnsTrue() {
        // Given
        String originalUrl = "https://www.example.com";
        String shortUrl = urlService.createShortUrl(originalUrl, userId1);
        String shortCode = shortUrl.substring(shortUrl.lastIndexOf("/") + 1);
        
        // When
        boolean accessible = urlService.isUrlAccessible(shortCode, userId1);
        
        // Then
        assertTrue(accessible);
    }
    
    @Test
    void testIsUrlAccessible_NonExistentUrl_ReturnsFalse() {
        // When
        boolean accessible = urlService.isUrlAccessible("nonexistent", userId1);
        
        // Then
        assertFalse(accessible);
    }
}