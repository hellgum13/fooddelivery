package com.example.fooddelivery.models;

import java.io.Serializable;

public class Manager extends User implements Serializable {
    private String restaurantId;
    private static final long serialVersionUID = 1L;

    public Manager(String id, String name, String phone, String email, String login, String password, String restaurantId) {
        super(id, name, phone, email, login, password, UserRole.MANAGER);
        this.restaurantId = restaurantId;
    }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }
}