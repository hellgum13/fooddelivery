package com.example.fooddelivery.models;

public class Appetizer extends MenuItem {
    private boolean isSpicy;
    private String description;

    public Appetizer(String id, String name, double price, boolean isSpicy, String description) {
        super(id, name, price, "Appetizer", true);
        this.isSpicy = isSpicy;
        this.description = description != null ? description : "";
    }

    // Обязательный геттер, который ты используешь в DataService
    public boolean isSpicy() {
        return isSpicy;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Appetizer{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", spicy=" + isSpicy +
                "}";
    }
}