package com.example.fooddelivery.models;

import java.io.Serializable;

/**
 * Базовый класс для элементов меню
 */
public class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String id;
    protected String name;
    protected double price; // ← КЛЮЧЕВОЕ ПОЛЕ: цена блюда
    protected String category;
    protected boolean available;

    /**
     * Создает элемент меню
     * @param id уникальный идентификатор
     * @param name название блюда
     * @param price цена в рублях
     * @param category категория (пицца, суши и т.д.)
     * @param available доступность
     */
    public MenuItem(String id, String name, double price, String category, boolean available) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID не может быть пустым");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название не может быть пустым");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        if (category == null) {
            category = "Общее";
        }

        this.id = id;
        this.name = name;
        this.price = price; // ← Сохраняем цену
        this.category = category;
        this.available = available;
    }

    // Геттеры
    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; } // ← КЛЮЧЕВОЙ МЕТОД
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }

    // Сеттеры
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        this.price = price;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return name + " - " + String.format("%.2f", price) + " ₽";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MenuItem)) return false;
        MenuItem that = (MenuItem) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}