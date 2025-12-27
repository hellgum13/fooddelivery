package com.example.fooddelivery.services;

import com.example.fooddelivery.models.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderService {
    private DataService dataService;
    private RestaurantService restaurantService;

    public OrderService(DataService dataService, RestaurantService restaurantService) {
        this.dataService = dataService;
        this.restaurantService = restaurantService;
    }

    /**
     * Создает новый заказ
     */
    public Order createOrder(String customerId, String restaurantId) {
        Customer customer = dataService.findCustomerById(customerId);
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);

        if (customer == null) {
            throw new IllegalArgumentException("Клиент не найден");
        }
        if (restaurant == null) {
            throw new IllegalArgumentException("Ресторан не найден");
        }
        if (!restaurant.isOpenNow()) {
            throw new IllegalStateException("Ресторан сейчас закрыт");
        }

        String orderId = "O" + (dataService.getOrders().size() + 1);
        Order order = new Order(orderId, customer, restaurant);
        dataService.addOrder(order);
        customer.addOrder(order);
        return order;
    }

    /**
     * Добавляет блюдо в заказ
     */
    public void addItemToOrder(String orderId, String menuItemId, int quantity) {
        Order order = dataService.findOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден");
        }
        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Нельзя добавить блюдо в завершенный заказ");
        }

        MenuItem menuItem = restaurantService.findMenuItemById(menuItemId);
        if (menuItem == null) {
            throw new IllegalArgumentException("Блюдо не найдено");
        }
        if (!menuItem.isAvailable()) {
            throw new IllegalStateException("Блюдо временно недоступно");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Количество должно быть положительным");
        }

        OrderItem orderItem = new OrderItem(menuItem, quantity, 0.0, "", menuItem.isAvailable());
        order.addItem(orderItem);
        dataService.saveData();
    }

    /**
     * Получает заказы клиента
     */
    public List<Order> getOrdersByCustomer(String customerId) {
        return dataService.getOrders().stream()
                .filter(order -> order.getCustomer().getId().equals(customerId))
                .collect(Collectors.toList());
    }

    /**
     * Получает заказы ресторана
     */
    public List<Order> getOrdersByRestaurant(String restaurantId) {
        return dataService.getOrders().stream()
                .filter(order -> order.getRestaurant().getId().equals(restaurantId))
                .collect(Collectors.toList());
    }

    /**
     * Получает все заказы
     */
    public List<Order> getAllOrders() {
        return dataService.getOrders();
    }

    /**
     * Изменяет статус заказа
     */
    public void updateOrderStatus(String orderId, OrderStatus newStatus) {
        Order order = dataService.findOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден");
        }

        OrderStatus currentStatus = order.getStatus();

        // Разрешённые переходы
        boolean allowed = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
            case PREPARING -> newStatus == OrderStatus.READY || newStatus == OrderStatus.CANCELLED;
            case READY -> newStatus == OrderStatus.ASSIGNED || newStatus == OrderStatus.CANCELLED;
            case ASSIGNED -> newStatus == OrderStatus.IN_DELIVERY || newStatus == OrderStatus.CANCELLED;
            case IN_DELIVERY -> newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false;
        };

        if (!allowed) {
            throw new IllegalStateException("Невозможно изменить статус с " + currentStatus.getDisplayName() + " на " + newStatus.getDisplayName());
        }

        order.setStatus(newStatus);
        dataService.saveData();
    }


    public List<MenuItem> getMenuByRestaurant(String restaurantId) {
        Restaurant restaurant = restaurantService.getRestaurantById(restaurantId);
        if (restaurant == null) {
            throw new IllegalArgumentException("Ресторан не найден");
        }
        return restaurant.getMenu();
    }

    public void assignCourier(String orderId, String courierId) {
        Order order = dataService.findOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден");
        }
        Courier courier = dataService.findCourierById(courierId);
        if (courier == null) {
            throw new IllegalArgumentException("Курьер не найден");
        }
        order.setCourier(courier);
        dataService.saveData();
    }

    /**
     * Добавляет отзыв к заказу
     */
    public void addReviewToOrder(String orderId, int rating, String comment) {
        Order order = dataService.findOrderById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Заказ не найден");
        }
        if (order.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Можно оставить отзыв только на доставленный заказ");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Рейтинг должен быть от 1 до 5");
        }

        // Создаем отзыв с правильными ID
        Review review = new Review(
                order.getCustomer().getId(),
                order.getRestaurant().getId(),
                rating,
                comment
        );
        order.setReview(review);

        // Обновляем рейтинг ресторана
        Restaurant restaurant = order.getRestaurant();
        double currentRating = restaurant.getRating();
        double newRating = (currentRating + rating) / 2.0;
        restaurant.setRating(newRating);

        dataService.saveData();
    }
}