package com.urlshortener.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class User {
    private final UUID id;
    private final Set<String> shortCodes;

    public User(UUID id) {
        this.id = id;
        this.shortCodes = new HashSet<>();
    }

    public UUID getId() { return id; }
    public Set<String> getShortCodes() { return new HashSet<>(shortCodes); }
    public void addShortCode(String shortCode) { shortCodes.add(shortCode); }
    public void removeShortCode(String shortCode) { shortCodes.remove(shortCode); }
    public boolean ownsShortCode(String shortCode) { return shortCodes.contains(shortCode); }
    public int getShortUrlCount() { return shortCodes.size(); }
}