package com.urlshortener.repository;

import com.urlshortener.model.ShortUrl;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class UrlRepository {
    private final ConcurrentHashMap<String, ShortUrl> storage = new ConcurrentHashMap<>();

    public void save(ShortUrl shortUrl) {
        if (shortUrl == null) throw new IllegalArgumentException("ShortUrl cannot be null");
        storage.put(shortUrl.getShortCode(), shortUrl);
    }

    public Optional<ShortUrl> findByShortCode(String shortCode) {
        if (shortCode == null || shortCode.trim().isEmpty()) return Optional.empty();
        return Optional.ofNullable(storage.get(shortCode));
    }

    public boolean delete(String shortCode) {
        return storage.remove(shortCode) != null;
    }

    public boolean exists(String shortCode) {
        return storage.containsKey(shortCode);
    }
    
    public int count() {
        return storage.size();
    }
    
    public void cleanupExpired() {
        storage.entrySet().removeIf(entry -> 
            entry.getValue() != null && entry.getValue().isExpired()
        );
    }
}