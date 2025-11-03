package com.urlshortener.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShortUrl {
    private final String shortCode;
    private final String originalUrl;
    private final UUID userId;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;
    private int clickLimit;
    private int clickCount;
    private boolean active;

    public ShortUrl(String shortCode, String originalUrl, UUID userId, 
                   LocalDateTime createdAt, int ttlHours, int clickLimit) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.userId = userId;
        this.createdAt = createdAt;
        this.expiresAt = createdAt.plusHours(ttlHours);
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

    public void setClickLimit(int clickLimit) { 
        this.clickLimit = clickLimit; 
        checkAndDeactivate();
    }
    
    public void incrementClickCount() { 
        this.clickCount++; 
        checkAndDeactivate();
    }
    
    public void deactivate() { 
        this.active = false; 
    }
    
    private void checkAndDeactivate() {
        if (clickCount >= clickLimit) {
            this.active = false;
        }
    }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canBeAccessed() {
        return active && !isExpired() && clickCount < clickLimit;
    }
    
    public String getStatus() {
        if (!active) return "Deactivated";
        if (isExpired()) return "Expired";
        if (clickCount >= clickLimit) return "Limit Reached";
        return "Active";
    }
}