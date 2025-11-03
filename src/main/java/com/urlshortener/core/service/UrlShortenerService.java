package com.urlshortener.core.service;

import com.urlshortener.core.model.ShortUrl;
import com.urlshortener.core.model.User;
import com.urlshortener.core.repository.UrlRepository;
import com.urlshortener.core.exception.UrlExpiredException;
import com.urlshortener.core.exception.UrlNotFoundException;
import com.urlshortener.infrastructure.util.HashGenerator;
import com.urlshortener.infrastructure.util.UrlValidator;
import com.urlshortener.infrastructure.config.AppConfig;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * сновной сервис для сокращения URL и управления короткими ссылками
 * еализует всю бизнес-логику приложения
 */
public class UrlShortenerService {
    private final UrlRepository urlRepository;
    private final UserService userService;
    private final AppConfig config;

    /**
     * онструктор сервиса сокращения URL
     * @param urlRepository репозиторий для работы с короткими ссылками
     * @param userService сервис для работы с пользователями
     * @param config конфигурация приложения
     */
    public UrlShortenerService(UrlRepository urlRepository, UserService userService, AppConfig config) {
        this.urlRepository = urlRepository;
        this.userService = userService;
        this.config = config;
    }

    /**
     * Создает короткую ссылку для указанного URL
     * @param originalUrl оригинальный URL для сокращения
     * @param userId идентификатор пользователя
     * @return короткая ссылка в формате baseUrl/shortCode
     * @throws IllegalArgumentException если URL невалиден
     */
    public String createShortUrl(String originalUrl, UUID userId) {
        UrlValidator.validateUrl(originalUrl);
        
        User user = userService.getOrCreateUser(userId);
        String shortCode = generateUniqueShortCode(originalUrl, userId);
        
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime expiresAt = createdAt.plusHours(config.getDefaultTtlHours());
        int clickLimit = config.getDefaultClickLimit();
        
        ShortUrl shortUrl = new ShortUrl(shortCode, originalUrl, userId, 
                                       createdAt, expiresAt, clickLimit);
        
        urlRepository.save(shortUrl);
        user.addShortCode(shortCode);
        
        return buildShortUrl(shortCode);
    }

    /**
     * олучает оригинальный URL по короткому коду
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @return оригинальный URL
     * @throws UrlNotFoundException если ссылка не найдена
     * @throws UrlExpiredException если ссылка просрочена или достигнут лимит переходов
     */
    public String getOriginalUrl(String shortCode, UUID userId) {
        ShortUrl shortUrl = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found: " + shortCode));
        
        if (!shortUrl.getUserId().equals(userId)) {
            throw new UrlNotFoundException("Short URL not found: " + shortCode);
        }
        
        if (shortUrl.isExpired()) {
            urlRepository.delete(shortCode);
            userService.getUser(userId).ifPresent(user -> user.removeShortCode(shortCode));
            throw new UrlExpiredException("Short URL has expired: " + shortCode);
        }
        
        if (!shortUrl.canBeAccessed()) {
            throw new UrlExpiredException("Click limit exceeded for URL: " + shortCode);
        }
        
        shortUrl.incrementClickCount();
        urlRepository.save(shortUrl);
        
        return shortUrl.getOriginalUrl();
    }

    /**
     * бновляет лимит переходов для короткой ссылки
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @param newLimit новый лимит переходов
     * @throws UrlNotFoundException если ссылка не найдена
     * @throws IllegalArgumentException если лимит невалиден
     */
    public void updateClickLimit(String shortCode, UUID userId, int newLimit) {
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        
        if (newLimit <= 0) {
            throw new IllegalArgumentException("Click limit must be positive");
        }
        
        if (shortUrl.getClickCount() >= newLimit) {
            shortUrl.deactivate();
        }
        
        shortUrl.setClickLimit(newLimit);
        urlRepository.save(shortUrl);
    }

    /**
     * даляет короткую ссылку
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @throws UrlNotFoundException если ссылка не найдена
     */
    public void deleteUrl(String shortCode, UUID userId) {
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        urlRepository.delete(shortCode);
        userService.getUser(userId).ifPresent(user -> user.removeShortCode(shortCode));
    }

    /**
     * олучает статистику по короткой ссылке
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @return строка с подробной статистикой
     * @throws UrlNotFoundException если ссылка не найдена
     */
    public String getUrlStats(String shortCode, UUID userId) {
        ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
        
        return String.format(
            "Short URL: %s\nOriginal: %s\nClicks: %d/%d\nCreated: %s\nExpires: %s\nStatus: %s",
            buildShortUrl(shortCode),
            shortUrl.getOriginalUrl(),
            shortUrl.getClickCount(),
            shortUrl.getClickLimit(),
            shortUrl.getCreatedAt(),
            shortUrl.getExpiresAt(),
            shortUrl.canBeAccessed() ? "Active" : "Inactive"
        );
    }

    /**
     * олучает объект короткой ссылки с проверкой прав доступа
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @return объект ShortUrl
     * @throws UrlNotFoundException если ссылка не найдена или нет доступа
     */
    private ShortUrl getShortUrlForUser(String shortCode, UUID userId) {
        ShortUrl shortUrl = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("Short URL not found"));
        
        if (!shortUrl.getUserId().equals(userId)) {
            throw new UrlNotFoundException("Short URL not found");
        }
        
        return shortUrl;
    }

    /**
     * енерирует уникальный короткий код для ссылки
     * @param originalUrl оригинальный URL
     * @param userId идентификатор пользователя
     * @return уникальный короткий код
     */
    private String generateUniqueShortCode(String originalUrl, UUID userId) {
        String baseString = originalUrl + userId.toString();
        String shortCode;
        
        do {
            shortCode = HashGenerator.generateShortHash(baseString + System.nanoTime());
        } while (urlRepository.findByShortCode(shortCode).isPresent());
        
        return shortCode;
    }

    /**
     * орматирует короткую ссылку для отображения
     * @param shortCode код короткой ссылки
     * @return полная короткая ссылка
     */
    private String buildShortUrl(String shortCode) {
        return config.getBaseUrl() + "/" + shortCode;
    }
    
    /**
     * ыполняет очистку просроченных ссылок
     */
    public void cleanupExpiredUrls() {
        urlRepository.cleanupExpiredUrls();
    }
    
    /**
     * роверяет доступность короткой ссылки
     * @param shortCode код короткой ссылки
     * @param userId идентификатор пользователя
     * @return true если ссылка доступна, false в противном случае
     */
    public boolean isUrlAccessible(String shortCode, UUID userId) {
        try {
            ShortUrl shortUrl = getShortUrlForUser(shortCode, userId);
            return shortUrl.canBeAccessed();
        } catch (UrlNotFoundException e) {
            return false;
        }
    }
}