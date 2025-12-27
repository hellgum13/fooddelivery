package com.example.fooddelivery.models;

import java.io.Serializable;

public class Admin extends User implements Serializable {
    private static final long serialVersionUID = 1L;
    public Admin(String id, String name, String phone, String email, String login, String password) {
        super(id, name, phone, email, login, password, UserRole.ADMIN);
    }
}