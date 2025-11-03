package com.urlshortener.core.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShortUrl {
    private final String shortCode;
    private final String originalUrl;
    private final UUID userId;
    private final LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private int clickLimit;
    private int clickCount;
    private boolean active;

    public ShortUrl(String shortCode, String originalUrl, UUID userId, 
                   LocalDateTime createdAt, LocalDateTime expiresAt, 
                   int clickLimit) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.clickLimit = clickLimit;
        this.clickCount = 0;
        this.active = true;
    }

    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public UUID getUserId() { return userId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public int getClickLimit() { return clickLimit; }
    public int getClickCount() { return clickCount; }
    public boolean isActive() { return active; }

    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
    public void setClickLimit(int clickLimit) { this.clickLimit = clickLimit; }
    
    public void incrementClickCount() { 
        this.clickCount++; 
        if (clickCount >= clickLimit) {
            this.active = false;
        }
    }
    
    public void deactivate() { this.active = false; }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canBeAccessed() {
        return active && !isExpired() && clickCount < clickLimit;
    }
}