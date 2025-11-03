package com.urlshortener.service;

import com.urlshortener.model.ShortUrl;
import com.urlshortener.model.User;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.repository.UserRepository;
import com.urlshortener.util.HashGenerator;
import com.urlshortener.util.UrlValidator;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * сновной сервис сокращения URL
 * еализует всю бизнес-логику приложения
 */
public class UrlShortenerService {
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final String baseUrl;
    private final int defaultTtlHours;
    private final int defaultClickLimit;
    
    public UrlShortenerService(UrlRepository urlRepository, UserRepository userRepository, 
                              String baseUrl, int defaultTtlHours, int defaultClickLimit) {
        this.urlRepository = urlRepository;
        this.userRepository = userRepository;
        this.baseUrl = baseUrl;
        this.defaultTtlHours = defaultTtlHours;
        this.defaultClickLimit = defaultClickLimit;
    }
    
    /**
     * Создает короткую ссылку для указанного URL
     */
    public String createShortUrl(String originalUrl, UUID userId) {
        UrlValidator.validate(originalUrl);
        
        User user = userRepository.getOrCreate(userId);
        String shortCode = generateUniqueShortCode(originalUrl, userId);
        
        ShortUrl shortUrl = new ShortUrl(
            shortCode, originalUrl, userId,
            LocalDateTime.now(), defaultTtlHours, defaultClickLimit
        );
        
        urlRepository.save(shortUrl);
        user.addShortCode(shortCode);
        
        return baseUrl + "/" + shortCode;
    }
    
    /**
     * олучает оригинальный URL по короткому коду
     */
    public String getOriginalUrl(String shortCode, UUID userId) {
        ShortUrl shortUrl = urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException("URL not found: " + shortCode));
        
        // роверка прав доступа
        if (!shortUrl.getUserId().equals(userId)) {
            throw new UrlNotFoundException("URL not found: " + shortCode);
        }
        
        // роверка срока действия
        if (shortUrl.isExpired()) {
            deleteUrl(shortCode, userId);
            throw new UrlExpiredException("URL has expired: " + shortCode);
        }
        
        // роверка лимита переходов
        if (!shortUrl.canBeAccessed()) {
            throw new UrlExpiredException("Click limit exceeded: " + shortCode);
        }
        
        // величиваем счетчик и сохраняем
        shortUrl.incrementClickCount();
        urlRepository.save(shortUrl);
        
        return shortUrl.getOriginalUrl();
    }
    
    /**
     * бновляет лимит переходов для ссылки
     */
    public void updateClickLimit(String shortCode, UUID userId, int newLimit) {
        if (newLimit <= 0) {
            throw new IllegalArgumentException("Click limit must be positive");
        }
        
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        shortUrl.setClickLimit(newLimit);
        urlRepository.save(shortUrl);
    }
    
    /**
     * даляет короткую ссылку
     */
    public void deleteUrl(String shortCode, UUID userId) {
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        urlRepository.delete(shortCode);
        userRepository.findById(userId).ifPresent(user -> 
            user.removeShortCode(shortCode)
        );
    }
    
    /**
     * олучает статистику по ссылке
     */
    public String getUrlStats(String shortCode, UUID userId) {
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        
        return String.format(
            "Short URL: %s/%s\nOriginal: %s\nClicks: %d/%d\nCreated: %s\nExpires: %s\nStatus: %s",
            baseUrl, shortCode,
            shortUrl.getOriginalUrl(),
            shortUrl.getClickCount(),
            shortUrl.getClickLimit(),
            shortUrl.getCreatedAt(),
            shortUrl.getExpiresAt(),
            shortUrl.getStatus()
        );
    }
    
    /**
     * роверяет доступность ссылки
     */
    public boolean isUrlAccessible(String shortCode, UUID userId) {
        try {
            ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
            return shortUrl.canBeAccessed();
        } catch (UrlNotFoundException e) {
            return false;
        }
    }
    
    /**
     * чищает просроченные ссылки
     */
    public void cleanupExpiredUrls() {
        urlRepository.cleanupExpired();
    }
    
    // риватные вспомогательные методы
    
    private ShortUrl getShortUrlForUser(String shortCode, UUID userId) {
        ShortUrl shortUrl = urlRepository.findByShortCode(shortCode)
            .orElseThrow(() -> new UrlNotFoundException("URL not found"));
        
        if (!shortUrl.getUserId().equals(userId)) {
            throw new UrlNotFoundException("URL not found");
        }
        
        return shortUrl;
    }
    
    private String generateUniqueShortCode(String originalUrl, UUID userId) {
        String baseString = originalUrl + userId.toString();
        String shortCode;
        
        // енерируем до тех пор, пока не получим уникальный код
        do {
            shortCode = HashGenerator.generateShortCode(baseString + System.nanoTime());
        } while (urlRepository.exists(shortCode));
        
        return shortCode;
    }
    
    // еттеры для конфигурации
    public String getBaseUrl() { return baseUrl; }
    public int getDefaultTtlHours() { return defaultTtlHours; }
    public int getDefaultClickLimit() { return defaultClickLimit; }
}