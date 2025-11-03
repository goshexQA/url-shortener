package com.urlshortener.core.repository;

import com.urlshortener.core.model.ShortUrl;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * епозиторий для хранения и управления короткими ссылками
 * спользует ConcurrentHashMap для потокобезопасного доступа
 * беспечивает базовые CRUD операции для ShortUrl объектов
 */
public class UrlRepository {
    private final ConcurrentHashMap<String, ShortUrl> urlStorage = new ConcurrentHashMap<>();

    /**
     * Сохраняет короткую ссылку в хранилище
     * @param shortUrl объект короткой ссылки для сохранения
     */
    public void save(ShortUrl shortUrl) {
        if (shortUrl == null) {
            throw new IllegalArgumentException("ShortUrl cannot be null");
        }
        urlStorage.put(shortUrl.getShortCode(), shortUrl);
    }

    /**
     * аходит короткую ссылку по её коду
     * @param shortCode уникальный код короткой ссылки
     * @return Optional с найденной ссылкой или empty если не найдена
     */
    public Optional<ShortUrl> findByShortCode(String shortCode) {
        if (shortCode == null || shortCode.trim().isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(urlStorage.get(shortCode));
    }

    /**
     * даляет короткую ссылку по её коду
     * @param shortCode уникальный код короткой ссылки для удаления
     * @return true если ссылка была удалена, false если не найдена
     */
    public boolean delete(String shortCode) {
        if (shortCode == null || shortCode.trim().isEmpty()) {
            return false;
        }
        return urlStorage.remove(shortCode) != null;
    }

    /**
     * чищает хранилище от просроченных ссылок
     * втоматически удаляет все ссылки, у которых истек срок действия
     */
    public void cleanupExpiredUrls() {
        urlStorage.entrySet().removeIf(entry -> {
            if (entry.getValue() == null) {
                return true;
            }
            return entry.getValue().isExpired();
        });
    }
    
    /**
     * роверяет существование короткой ссылки
     * @param shortCode код для проверки
     * @return true если ссылка существует, false в противном случае
     */
    public boolean exists(String shortCode) {
        return urlStorage.containsKey(shortCode);
    }
    
    /**
     * озвращает количество хранимых ссылок
     * @return общее количество ссылок в хранилище
     */
    public int count() {
        return urlStorage.size();
    }
}