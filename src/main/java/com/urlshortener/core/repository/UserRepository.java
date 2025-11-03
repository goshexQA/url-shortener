package com.urlshortener.core.repository;

import com.urlshortener.core.model.User;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * епозиторий для хранения и управления пользователями
 * спользует ConcurrentHashMap для потокобезопасного доступа
 * беспечивает базовые операции для User объектов
 */
public class UserRepository {
    private final ConcurrentHashMap<UUID, User> userStorage = new ConcurrentHashMap<>();

    /**
     * Сохраняет пользователя в хранилище
     * @param user объект пользователя для сохранения
     */
    public void save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        userStorage.put(user.getId(), user);
    }

    /**
     * аходит пользователя по его UUID
     * @param userId уникальный идентификатор пользователя
     * @return Optional с найденным пользователем или empty если не найден
     */
    public Optional<User> findById(UUID userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(userStorage.get(userId));
    }
    
    /**
     * Создает или возвращает существующего пользователя
     * @param userId идентификатор пользователя
     * @return существующий или новый пользователь
     */
    public User getOrCreate(UUID userId) {
        return userStorage.computeIfAbsent(userId, User::new);
    }
    
    /**
     * роверяет существование пользователя
     * @param userId идентификатор для проверки
     * @return true если пользователь существует, false в противном случае
     */
    public boolean exists(UUID userId) {
        return userStorage.containsKey(userId);
    }
    
    /**
     * озвращает количество зарегистрированных пользователей
     * @return общее количество пользователей в хранилище
     */
    public int count() {
        return userStorage.size();
    }
}