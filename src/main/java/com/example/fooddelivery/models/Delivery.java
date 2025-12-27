package com.example.fooddelivery.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.Duration;

public class Delivery implements Serializable  {
    private String id;
    private Order order;
    private Courier courier;
    private LocalDateTime assignedTime;
    private LocalDateTime pickupTime;
    private LocalDateTime deliveryTime;
    private String status; // можно оставить как String для Delivery
    private double distanceKm;
    private String deliveryAddress;
    private static final long serialVersionUID = 1L;

    public Delivery(String id, Order order, Courier courier, double distanceKm) {
        this.id = validateId(id);
        this.order = order;
        this.courier = courier;
        this.distanceKm = validateDistance(distanceKm);
        this.deliveryAddress = order.getCustomer().getAddress();
        this.assignedTime = LocalDateTime.now();
        this.status = "assigned";
    }

    // В классе Delivery.java

    public String getId() {
        return id;
    }


    public Courier getCourier() {
        return courier;
    }

    public LocalDateTime getAssignedTime() {
        return assignedTime;
    }

    public LocalDateTime getPickupTime() {
        return pickupTime;
    }

    public LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }

    public String getStatus() {
        return status;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    private String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Delivery ID cannot be null or empty");
        }
        return id.trim();
    }

    private double validateDistance(double distance) {
        if (distance < 0) {
            throw new IllegalArgumentException("Distance cannot be negative");
        }
        return distance;
    }

    // В классе Delivery.java
    public Order getOrder() {
        return order;
    }

    public void pickUp() {
        if (!"assigned".equals(status)) {
            throw new IllegalStateException("Cannot pick up: delivery is not assigned");
        }
        this.pickupTime = LocalDateTime.now();
        this.status = "picked_up";
        // ✅ Правильное обновление статуса заказа:
        order.setStatus(OrderStatus.IN_DELIVERY); // ← ИСПРАВЛЕНО
    }

    public void startDelivery() {
        if (!"picked_up".equals(status)) {
            throw new IllegalStateException("Cannot start delivery: item not picked up");
        }
        this.status = "out_for_delivery";
        // Статус заказа уже IN_DELIVERY, больше не меняем
    }

    public void deliver() {
        if (!"out_for_delivery".equals(status) && !"picked_up".equals(status)) {
            throw new IllegalStateException("Cannot deliver: not out for delivery");
        }
        this.deliveryTime = LocalDateTime.now();
        this.status = "delivered";
        // ✅ Правильное завершение заказа:
        order.setStatus(OrderStatus.DELIVERED); // ← ИСПРАВЛЕНО
    }

    public void fail(String reason) {
        this.status = "failed";
        order.setStatus(OrderStatus.CANCELLED); // ← ИСПРАВЛЕНО
        System.err.println("Delivery failed: " + reason);
    }

    // ... остальные геттеры без изменений ...
}