package com.urlshortener.core.service;

import com.urlshortener.core.model.User;
import com.urlshortener.core.repository.UserRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * Сервис для управления пользователями
 * беспечивает создание и получение пользователей, управление их ссылками
 */
public class UserService {
    private final UserRepository userRepository;

    /**
     * онструктор сервиса пользователей
     * @param userRepository репозиторий для работы с пользователями
     */
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * олучает существующего пользователя или создает нового
     * @param userId уникальный идентификатор пользователя
     * @return объект пользователя (существующий или новый)
     */
    public User getOrCreateUser(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return userRepository.getOrCreate(userId);
    }

    /**
     * аходит пользователя по идентификатору
     * @param userId уникальный идентификатор пользователя
     * @return Optional с пользователем или empty если не найден
     */
    public Optional<User> getUser(UUID userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId);
    }
    
    /**
     * роверяет существование пользователя
     * @param userId идентификатор пользователя для проверки
     * @return true если пользователь существует, false в противном случае
     */
    public boolean userExists(UUID userId) {
        return userRepository.exists(userId);
    }
    
    /**
     * роверяет, принадлежит ли короткая ссылка пользователю
     * @param userId идентификатор пользователя
     * @param shortCode код короткой ссылки
     * @return true если ссылка принадлежит пользователю, false в противном случае
     */
    public boolean userOwnsShortCode(UUID userId, String shortCode) {
        Optional<User> user = getUser(userId);
        return user.isPresent() && user.get().ownsShortCode(shortCode);
    }
}