package com.example.fooddelivery.models;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Restaurant implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String address;
    private String cuisineType;
    private LocalTime openTime;
    private LocalTime closeTime;
    private double rating;
    private List<MenuItem> menu;
    private List<Review> reviews;

    public Restaurant(String id, String name, String address, String cuisineType,
                      LocalTime openTime, LocalTime closeTime) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.address = validateAddress(address);
        this.cuisineType = validateCuisine(cuisineType);
        this.openTime = openTime != null ? openTime : LocalTime.of(8, 0);
        this.closeTime = closeTime != null ? closeTime : LocalTime.of(22, 0);
        this.rating = 4.0;
        this.menu = new ArrayList<>();
        this.reviews = new ArrayList<>();
    }

    public void setRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        this.rating = rating;
    }

    private String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant ID cannot be null or empty");
        }
        return id.trim();
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Restaurant name cannot be null or empty");
        }
        return name.trim();
    }

    private String validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be null or empty");
        }
        return address.trim();
    }

    private String validateCuisine(String cuisine) {
        if (cuisine == null || cuisine.trim().isEmpty()) {
            throw new IllegalArgumentException("Cuisine type cannot be null or empty");
        }
        return cuisine.trim();
    }

    public void addMenuItem(MenuItem item) {
        if (item == null) throw new IllegalArgumentException("Menu item cannot be null");
        menu.add(item);
    }

    public void removeMenuItem(MenuItem item) {
        menu.remove(item);
    }

    public void addReview(Review review) {
        if (review == null) throw new IllegalArgumentException("Review cannot be null");
        reviews.add(review);
        recalculateRating();
    }

    private void recalculateRating() {
        if (reviews.isEmpty()) {
            this.rating = 4.0;
        } else {
            this.rating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElse(4.0);
        }
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCuisineType() { return cuisineType; }
    public LocalTime getOpenTime() { return openTime; }
    public LocalTime getCloseTime() { return closeTime; }
    public double getRating() { return rating; }
    public List<MenuItem> getMenu() { return new ArrayList<>(menu); }
    public List<Review> getReviews() { return new ArrayList<>(reviews); }

    // Проверка, открыт ли ресторан сейчас
    public boolean isOpenNow() {
        LocalTime now = LocalTime.now();
        return !now.isBefore(openTime) && now.isBefore(closeTime);
    }

    // Поиск блюд по категории
    public List<MenuItem> getMenuByCategory(String category) {
        return menu.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .filter(MenuItem::isAvailable)
                .toList();
    }

    // Поиск блюд по названию (частичное совпадение)
    public List<MenuItem> searchMenu(String keyword) {
        return menu.stream()
                .filter(item -> item.getName().toLowerCase().contains(keyword.toLowerCase()))
                .filter(MenuItem::isAvailable)
                .toList();
    }

    @Override
    public String toString() {
        return "Restaurant{" +
                "name='" + name + '\'' +
                ", cuisine='" + cuisineType + '\'' +
                ", rating=" + rating +
                ", menuSize=" + menu.size() +
                ", open=" + openTime + "-" + closeTime +
                '}';
    }
}