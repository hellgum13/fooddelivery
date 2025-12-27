package com.example.fooddelivery.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Courier extends User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String vehicleType;
    private boolean isAvailable;
    private double rating;
    private List<Delivery> deliveryHistory;
    private int totalDeliveries;
    private double totalDistance;

    public Courier(String id, String name, String phone, String email, String login, String password, String vehicleType) {
        super(id, name, phone, email, login, password, UserRole.COURIER);
        this.vehicleType = validateVehicleType(vehicleType);
        this.isAvailable = true;
        this.rating = 4.5;
        this.deliveryHistory = new ArrayList<>();
        this.totalDeliveries = 0;
        this.totalDistance = 0.0;
    }

    private String validateVehicleType(String type) {
        List<String> validTypes = List.of("Пеший", "Велосипед", "Мотоцикл", "Автомобиль");
        if (type == null || type.trim().isEmpty() || !validTypes.contains(type)) {
            throw new IllegalArgumentException("Invalid vehicle type: " + type);
        }
        return type.trim();
    }

    public void addDelivery(Delivery delivery) {
        if (delivery != null) {
            deliveryHistory.add(delivery);
            totalDeliveries++;
            totalDistance += delivery.getDistanceKm();
        }
    }

    public double calculateAverageRating() {
        if (deliveryHistory.isEmpty()) return rating;
        // В реальном проекте можно хранить отдельно рейтинги
        return rating;
    }

    public double getEfficiencyScore() {
        if (totalDistance == 0) return 0.0;
        return totalDeliveries / totalDistance;
    }

    // Геттеры и сеттеры
    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = validateVehicleType(vehicleType); }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public double getRating() { return rating; }
    public void setRating(double rating) {
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 0 and 5");
        }
        this.rating = rating;
    }
    public List<Delivery> getDeliveryHistory() { return new ArrayList<>(deliveryHistory); }
    public int getTotalDeliveries() { return totalDeliveries; }
    public double getTotalDistance() { return totalDistance; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Courier)) return false;
        Courier courier = (Courier) o;
        return isAvailable == courier.isAvailable &&
                Double.compare(courier.rating, rating) == 0 &&
                Double.compare(courier.totalDeliveries, totalDeliveries) == 0 &&
                Double.compare(courier.totalDistance, totalDistance) == 0 &&
                Objects.equals(vehicleType, courier.vehicleType) &&
                Objects.equals(deliveryHistory, courier.deliveryHistory) &&
                super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), vehicleType, isAvailable, rating, deliveryHistory, totalDeliveries, totalDistance);
    }

    @Override
    public String toString() {
        return "Courier{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", vehicle='" + vehicleType + '\'' +
                ", rating=" + rating +
                ", deliveries=" + totalDeliveries +
                '}';
    }
}