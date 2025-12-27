package com.example.fooddelivery.models;

import java.io.Serializable;

/**
 * Элемент заказа — позиция в заказе
 */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private MenuItem menuItem;
    private int quantity;
    private double price; // Цена на момент заказа
    private double discountPercent; // Скидка в процентах (0.0 - 100.0)
    private String specialInstructions;
    private boolean isAvailable;

    /**
     * Создает элемент заказа
     * @param menuItem блюдо из меню
     * @param quantity количество
     * @param discountPercent скидка в процентах
     * @param specialInstructions специальные инструкции
     * @param isAvailable доступность блюда
     */
    public OrderItem(MenuItem menuItem, int quantity, double discountPercent, String specialInstructions, boolean isAvailable) {
        if (menuItem == null) {
            throw new IllegalArgumentException("MenuItem cannot be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100");
        }

        this.menuItem = menuItem;
        this.quantity = quantity;
        this.price = menuItem.getPrice(); // Сохраняем цену на момент заказа
        this.discountPercent = discountPercent;
        this.specialInstructions = specialInstructions != null ? specialInstructions : "";
        this.isAvailable = isAvailable;
    }

    // Геттеры
    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getDiscountPercent() { return discountPercent; } // ← НОВЫЙ МЕТОД
    public String getSpecialInstructions() { return specialInstructions; }
    public boolean isAvailable() { return isAvailable; }

    // Сеттеры
    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        this.quantity = quantity;
    }

    public void setDiscountPercent(double discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100");
        }
        this.discountPercent = discountPercent;
    }

    public void setSpecialInstructions(String specialInstructions) {
        this.specialInstructions = specialInstructions != null ? specialInstructions : "";
    }

    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    /**
     * Получает общую стоимость этой позиции (без учета скидки)
     */
    public double getSubtotal() {
        return price * quantity;
    }

    /**
     * Получает сумму скидки
     */
    public double getDiscountAmount() {
        return getSubtotal() * (discountPercent / 100.0);
    }

    /**
     * Получает итоговую стоимость этой позиции (с учетом скидки)
     */
    public double getTotalPrice() {
        return getSubtotal() - getDiscountAmount();
    }

    /**
     * Получает название блюда
     */
    public String getItemName() {
        return menuItem != null ? menuItem.getName() : "Unknown Item";
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "item='" + getItemName() + '\'' +
                ", quantity=" + quantity +
                ", price=" + price +
                ", discount=" + discountPercent + "%" +
                ", total=" + getTotalPrice() +
                ", available=" + isAvailable +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrderItem)) return false;
        OrderItem that = (OrderItem) o;
        return menuItem.getId().equals(that.menuItem.getId());
    }

    @Override
    public int hashCode() {
        return menuItem.getId().hashCode();
    }
}