package com.example.fooddelivery.models;

public class MainCourse extends MenuItem {
    private int preparationTime; // в минутах
    private String description;

    public MainCourse(String id, String name, double price, String category, int preparationTime, String description) {
        super(id, name, price, category, true);
        this.preparationTime = validatePreparationTime(preparationTime);
        this.description = description != null ? description : "";
    }

    private int validatePreparationTime(int time) {
        if (time <= 0) {
            throw new IllegalArgumentException("Preparation time must be positive");
        }
        return time;
    }

    // Обязательный геттер, который ты используешь в DataService
    public int getPreparationTime() {
        return preparationTime;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "MainCourse{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", preparationTime=" + preparationTime +
                " min}";
    }
}