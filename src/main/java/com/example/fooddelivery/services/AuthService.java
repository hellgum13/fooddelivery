package com.example.fooddelivery.services;

import com.example.fooddelivery.models.User;

/**
 * Сервис аутентификации пользователей
 */
public class AuthService {
    private DataService dataService;
    private User currentUser;

    /**
     * Создаёт сервис аутентификации
     * @param dataService сервис данных для проверки учётных записей
     */
    public AuthService(DataService dataService) {
        this.dataService = dataService;
        this.currentUser = null;
    }

    /**
     * Аутентифицирует пользователя по логину и паролю
     * @param login логин пользователя
     * @param password пароль пользователя
     * @return пользователь, если аутентификация успешна, иначе null
     */
    public User authenticate(String login, String password) {
        User user = dataService.authenticate(login, password);
        if (user != null) {
            this.currentUser = user;
        }
        return user;
    }

    /**
     * Проверяет, авторизован ли пользователь
     * @return true, если пользователь авторизован
     */
    public boolean isAuthenticated() {
        return currentUser != null;
    }

    /**
     * Получает текущего авторизованного пользователя
     * @return текущий пользователь или null, если не авторизован
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Выполняет выход из системы
     */
    public void logout() {
        this.currentUser = null;
    }

    /**
     * Регистрирует нового клиента
     */
    public User registerCustomer(String name, String phone, String email, String login, String password, String address) {
        return dataService.registerCustomer(name, phone, email, login, password, address);
    }

    /**
     * Регистрирует нового курьера
     */
    public User registerCourier(String name, String phone, String email, String login, String password, String vehicleType) {
        return dataService.registerCourier(name, phone, email, login, password, vehicleType);
    }
}