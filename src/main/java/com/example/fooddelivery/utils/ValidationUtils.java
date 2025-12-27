package com.example.fooddelivery.utils;

import java.util.List;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("\\+?\\d{10,15}");

    public static String validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Неверный формат email: " + email);
        }
        return email.toLowerCase().trim();
    }

    public static String validatePhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Неверный формат телефона: " + phone);
        }
        return phone.trim();
    }

    public static String validateNonEmpty(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не может быть пустым");
        }
        return value.trim();
    }

    public static double validatePositive(double value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " должен быть положительным");
        }
        return value;
    }

    public static int validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }
        return rating;
    }

    public static String validateId(String id, String type) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException(type + " ID не может быть пустым");
        }
        return id.trim();
    }

    public static boolean isValidStatus(String status) {
        return List.of("pending", "confirmed", "preparing", "out_for_delivery", "delivered", "cancelled").contains(status);
    }
}