package com.example.fooddelivery.models;

import java.time.LocalDateTime;
import java.util.UUID;

public class Review {
    private String id;
    private String customerId;
    private String restaurantId;
    private int rating; // 1-5
    private String comment;
    private LocalDateTime reviewDate;
    private boolean isEdited;

    public Review(String customerId, String restaurantId, int rating, String comment) {
        this.id = "R" + UUID.randomUUID().toString().substring(0, 8); // ← Генерируем ID
        this.customerId = validateId(customerId);
        this.restaurantId = validateId(restaurantId);
        this.rating = validateRating(rating);
        this.comment = comment != null ? comment : "";
        this.reviewDate = LocalDateTime.now();
        this.isEdited = false;
    }

    private String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be null or empty");
        }
        return id.trim();
    }

    private int validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        return rating;
    }

    public void editComment(String newComment) {
        this.comment = newComment != null ? newComment : "";
        this.isEdited = true;
        this.reviewDate = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getRestaurantId() { return restaurantId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public LocalDateTime getReviewDate() { return reviewDate; }
    public boolean isEdited() { return isEdited; }

    @Override
    public String toString() {
        return "Review{" +
                "id='" + id + '\'' +
                ", customer=" + customerId +
                ", restaurant=" + restaurantId +
                ", rating=" + rating +
                ", comment='" + comment + '\'' +
                ", edited=" + isEdited +
                '}';
    }
}