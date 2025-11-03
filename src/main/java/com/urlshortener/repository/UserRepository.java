package com.urlshortener.repository;

import com.urlshortener.model.User;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UserRepository {
    private final ConcurrentHashMap<UUID, User> storage = new ConcurrentHashMap<>();

    public void save(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null");
        storage.put(user.getId(), user);
    }

    public Optional<User> findById(UUID userId) {
        if (userId == null) return Optional.empty();
        return Optional.ofNullable(storage.get(userId));
    }
    
    public User getOrCreate(UUID userId) {
        return storage.computeIfAbsent(userId, User::new);
    }

    public boolean exists(UUID userId) {
        return storage.containsKey(userId);
    }
    
    public int count() {
        return storage.size();
    }
}