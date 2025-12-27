package com.example.fooddelivery.services;

import com.example.fooddelivery.models.*;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {
    private final DataService dataService;

    public AnalyticsService(DataService dataService) {
        this.dataService = dataService;
    }

    // Метод взвешенных показателей для оценки эффективности ресторана
    public Map<String, Double> getRestaurantPerformanceScores() {
        return dataService.getRestaurants().stream()
                .collect(Collectors.toMap(
                        Restaurant::getName,
                        this::calculateRestaurantScore
                ));
    }

    private double calculateRestaurantScore(Restaurant r) {
        double avgRating = r.getRating(); // вес 0.4
        double orderCount = dataService.getOrders().stream()
                .filter(o -> o.getRestaurant().getId().equals(r.getId()))
                .count(); // вес 0.3
        double completedRate = dataService.getOrders().stream()
                .filter(o -> o.getRestaurant().getId().equals(r.getId()))
                .mapToDouble(o -> "delivered".equals(o.getStatus()) ? 1.0 : 0.0)
                .average()
                .orElse(0.0); // вес 0.3

        // Нормализуем orderCount (например, макс 100 заказов = 1.0)
        double normalizedOrders = Math.min(orderCount / 100.0, 1.0);

        return 0.4 * avgRating / 5.0 + 0.3 * normalizedOrders + 0.3 * completedRate;
    }

    // Простая кластеризация по затратам клиентов (низкие/средние/высокие)
    public Map<String, List<Customer>> clusterCustomersBySpending() {
        List<Customer> customers = dataService.getCustomers();
        double avg = customers.stream().mapToDouble(Customer::getTotalSpent).average().orElse(0.0);
        double thresholdLow = avg * 0.6;
        double thresholdHigh = avg * 1.4;

        Map<String, List<Customer>> clusters = new HashMap<>();
        clusters.put("low", new ArrayList<>());
        clusters.put("medium", new ArrayList<>());
        clusters.put("high", new ArrayList<>());

        for (Customer c : customers) {
            double spent = c.getTotalSpent();
            if (spent < thresholdLow) {
                clusters.get("low").add(c);
            } else if (spent > thresholdHigh) {
                clusters.get("high").add(c);
            } else {
                clusters.get("medium").add(c);
            }
        }
        return clusters;
    }

    // Статистика: популярные блюда
    public List<MenuItem> getTopMenuItems(int topN) {
        Map<MenuItem, Long> itemCounts = dataService.getOrders().stream()
                .flatMap(o -> o.getMenuItems().stream())
                .collect(Collectors.groupingBy(item -> item, Collectors.counting()));

        return itemCounts.entrySet().stream()
                .sorted(Map.Entry.<MenuItem, Long>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}