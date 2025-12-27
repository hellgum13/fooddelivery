package com.example.fooddelivery.services;

import com.example.fooddelivery.models.*;
import java.util.List;
import java.util.stream.Collectors;

public class DeliveryService {
    private final DataService dataService;

    public DeliveryService(DataService dataService) {
        this.dataService = dataService;
    }

    public void assignDelivery(String orderId, String courierId, double distanceKm) {
        Order order = dataService.findOrderById(orderId);
        Courier courier = dataService.findCourierById(courierId);
        if (order == null || courier == null) {
            throw new IllegalArgumentException("Invalid order or courier ID");
        }
        if (!courier.isAvailable()) {
            throw new IllegalStateException("Courier is not available");
        }
        if (order.getStatus() != OrderStatus.READY) {
            throw new IllegalStateException("Order is not ready for delivery");
        }

        Delivery delivery = new Delivery(generateDeliveryId(), order, courier, distanceKm);
        order.setDelivery(delivery);
        courier.addDelivery(delivery); // ✅ Теперь метод существует!
        courier.setAvailable(false);
    }

    public void markPickedUp(String deliveryId) {
        Delivery delivery = findDeliveryById(deliveryId);
        if (delivery != null) {
            delivery.pickUp();
            delivery.getOrder().setStatus(OrderStatus.IN_DELIVERY);
        }
    }

    public void markDelivered(String deliveryId) {
        Delivery delivery = findDeliveryById(deliveryId);
        if (delivery != null) {
            delivery.deliver();
            delivery.getOrder().setStatus(OrderStatus.DELIVERED);
        }
    }

    private Delivery findDeliveryById(String deliveryId) {
        return dataService.getOrders().stream()
                .map(Order::getDelivery)
                .filter(d -> d != null && d.getId().equals(deliveryId))
                .findFirst()
                .orElse(null);
    }

    private String generateDeliveryId() {
        return "D" + (dataService.getOrders().size() + 1000);
    }
}