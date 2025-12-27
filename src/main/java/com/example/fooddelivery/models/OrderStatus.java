package com.example.fooddelivery.models;

public enum OrderStatus {
    PENDING("Ожидает подтверждения"),
    CONFIRMED("Подтверждён"),
    PREPARING("Готовится"),
    READY("Готов к выдаче"),
    ASSIGNED("Назначен курьер"),
    IN_DELIVERY("В доставке"),
    DELIVERED("Доставлен"),
    CANCELLED("Отменён");

    private final String displayName;

    OrderStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}