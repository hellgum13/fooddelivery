package com.example.fooddelivery.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtils {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public static String format(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(FORMATTER) : "—";
    }

    public static String timeAgo(LocalDateTime past) {
        if (past == null) return "—";
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(past, now);
        if (minutes < 1) return "только что";
        if (minutes < 60) return minutes + " мин назад";
        long hours = minutes / 60;
        if (hours < 24) return hours + " ч назад";
        long days = hours / 24;
        return days + " дн. назад";
    }

    // Расчёт времени доставки (в минутах)
    public static int calculateDeliveryMinutes(double distanceKm) {
        // 5 минут на км + 10 минут на оформление
        return (int) Math.ceil(distanceKm * 5 + 10);
    }

    // Получение времени окончания доставки
    public static LocalDateTime getEstimatedDeliveryTime(LocalDateTime pickupTime, double distanceKm) {
        if (pickupTime == null) return null;
        int minutes = calculateDeliveryMinutes(distanceKm);
        return pickupTime.plusMinutes(minutes);
    }
}