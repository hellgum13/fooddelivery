package com.example.fooddelivery.services;

import com.example.fooddelivery.models.MenuItem;
import com.example.fooddelivery.models.Restaurant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class RestaurantService {
    private DataService dataService;

    public RestaurantService(DataService dataService) {
        this.dataService = dataService;
    }

    // Добавить ресторан
    public void addRestaurant(Restaurant restaurant) {
        dataService.addRestaurant(restaurant);
    }

    // Удалить ресторан
    public void removeRestaurant(String restaurantId) {
        dataService.getRestaurants().removeIf(r -> r.getId().equals(restaurantId));
        dataService.saveData();
    }

    // Получить все рестораны
    public List<Restaurant> getAllRestaurants() {
        return dataService.getRestaurants();
    }

    // Найти ресторан по ID
    public Restaurant getRestaurantById(String id) {
        return dataService.getRestaurants().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // Поиск ресторанов по названию, адресу или кухне
    public List<Restaurant> searchRestaurants(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllRestaurants();
        }
        String lowerKeyword = keyword.toLowerCase();
        return dataService.getRestaurants().stream()
                .filter(r -> r.getName().toLowerCase().contains(lowerKeyword) ||
                        r.getAddress().toLowerCase().contains(lowerKeyword) ||
                        r.getCuisineType().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }

    // Поиск ресторанов по категории блюд
    public List<Restaurant> searchRestaurantsByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return getAllRestaurants();
        }
        return dataService.getRestaurants().stream()
                .filter(r -> r.getMenu().stream().anyMatch(item ->
                        item.getCategory().equalsIgnoreCase(category)))
                .collect(Collectors.toList());
    }

    // Проверка, открыт ли ресторан сейчас
    public boolean isRestaurantOpenNow(String restaurantId) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        return restaurant != null && restaurant.isOpenNow();
    }

    // Получить доступные (открытые) рестораны
    public List<Restaurant> getAvailableRestaurants() {
        return dataService.getRestaurants().stream()
                .filter(Restaurant::isOpenNow)
                .collect(Collectors.toList());
    }

    // Поиск блюда по ID во всех ресторанах
    public MenuItem findMenuItemById(String menuItemId) {
        return dataService.getRestaurants().stream()
                .flatMap(r -> r.getMenu().stream())
                .filter(item -> item.getId().equals(menuItemId))
                .findFirst()
                .orElse(null);
    }

    // Поиск ресторанов по рейтингу (выше указанного значения)
    public List<Restaurant> getRestaurantsByMinRating(double minRating) {
        return dataService.getRestaurants().stream()
                .filter(r -> r.getRating() >= minRating)
                .collect(Collectors.toList());
    }

    // Получить топ-N ресторанов по рейтингу
    public List<Restaurant> getTopRestaurants(int limit) {
        return dataService.getRestaurants().stream()
                .sorted((r1, r2) -> Double.compare(r2.getRating(), r1.getRating()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // Получить меню ресторана по ID
    public List<MenuItem> getMenuByRestaurant(String restaurantId) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Ресторан не найден");
        }
        return restaurant.getMenu();
    }
}