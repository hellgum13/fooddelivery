package com.example.fooddelivery.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private String id;
    private Customer customer;
    private Restaurant restaurant;
    private List<OrderItem> items;
    private LocalDateTime orderTime;
    private LocalDateTime estimatedDeliveryTime;
    private OrderStatus status;
    private Payment payment;
    private Delivery delivery;
    private Review review;
    private double totalDiscount;
    private double finalTotal;
    private static final long serialVersionUID = 1L;
    private Courier courier;
    private LocalDateTime createdAt;

    // Конструктор для создания нового заказа
    public Order(String id, Customer customer, Restaurant restaurant) {
        this.id = validateId(id);
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>();
        this.orderTime = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.totalDiscount = 0.0;
        this.finalTotal = 0.0;
        this.createdAt = LocalDateTime.now();
    }

    // Конструктор для загрузки из файла (с сохранённой суммой)
    // Конструктор для загрузки из файла
    public Order(String id, Customer customer, Restaurant restaurant, OrderStatus status, double finalTotal) {
        this.id = validateId(id);
        this.customer = customer;
        this.restaurant = restaurant;
        this.items = new ArrayList<>(); // Элементы будут пустыми — нормально
        this.orderTime = LocalDateTime.now();
        this.status = status;
        this.totalDiscount = 0.0;
        this.finalTotal = finalTotal; // ← СОХРАНЯЕМ СУММУ ИЗ ФАЙЛА
        this.createdAt = LocalDateTime.now();
    }

    // В Order.java
    public void setStatusDirect(OrderStatus status) {
        this.status = status;
    }

    private String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID cannot be null or empty");
        }
        return id.trim();
    }

    public void addItem(OrderItem item) {
        if (item == null) throw new IllegalArgumentException("Order item cannot be null");
        items.add(item);
        recalculateTotals();
    }

    public void removeItem(OrderItem item) {
        if (items.remove(item)) {
            recalculateTotals();
        }
    }

    private void recalculateTotals() {
        totalDiscount = items.stream()
                .mapToDouble(item -> item.getMenuItem().getPrice() * item.getQuantity() * item.getDiscountPercent() / 100)
                .sum();
        // ОБНОВЛЯЕМ finalTotal
        finalTotal = items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public double getTotalDiscount() { return totalDiscount; }

    public boolean canTransitionTo(OrderStatus newStatus) {
        switch (this.status) {
            case PENDING:
                return newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED:
                return newStatus == OrderStatus.PREPARING || newStatus == OrderStatus.CANCELLED;
            case PREPARING:
                return newStatus == OrderStatus.READY || newStatus == OrderStatus.CANCELLED;
            case READY:
                return newStatus == OrderStatus.ASSIGNED || newStatus == OrderStatus.CANCELLED;
            case ASSIGNED:
                return newStatus == OrderStatus.IN_DELIVERY || newStatus == OrderStatus.CANCELLED;
            case IN_DELIVERY:
                return newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.CANCELLED;
            case DELIVERED:
            case CANCELLED:
                return false;
            default:
                return false;
        }
    }



    // УДАЛИ СТАРЫЙ МЕТОД setStatus() И ЗАМЕНИ НА:

    // Для внешнего использования (с проверкой)
    public void setStatus(OrderStatus status) {
        if (!canTransitionTo(status)) {
            throw new IllegalStateException("Невозможно изменить статус с " + this.status.getDisplayName() + " на " + status.getDisplayName());
        }
        this.status = status;
    }

    public void setFinalTotal(double total) {
        this.finalTotal = total;
    }

    public void setEstimatedDeliveryTime(LocalDateTime time) {
        this.estimatedDeliveryTime = time;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public void setDelivery(Delivery delivery) {
        this.delivery = delivery;
    }

    public void setReview(Review review) {
        this.review = review;
    }

    public List<MenuItem> getMenuItems() {
        return items.stream()
                .map(OrderItem::getMenuItem)
                .toList();
    }

    // Геттер суммы — возвращает сохранённую сумму из файла
    public double getTotalAmount() {
        return finalTotal;
    }

    public boolean canConfirm() {
        return items.stream().allMatch(item -> item.getMenuItem().isAvailable());
    }

    public boolean isCompleted() {
        return status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED;
    }

    // Геттеры
    public String getId() { return id; }
    public Customer getCustomer() { return customer; }
    public Restaurant getRestaurant() { return restaurant; }
    public List<OrderItem> getItems() { return new ArrayList<>(items); }
    public LocalDateTime getOrderTime() { return orderTime; }
    public LocalDateTime getEstimatedDeliveryTime() { return estimatedDeliveryTime; }
    public OrderStatus getStatus() { return status; }
    public Payment getPayment() { return payment; }
    public Delivery getDelivery() { return delivery; }
    public Review getReview() { return review; }
    public Courier getCourier() { return courier; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCourier(Courier courier) { this.courier = courier; }

    @Override
    public String toString() {
        return "Order{" +
                "id='" + id + '\'' +
                ", customer=" + customer.getName() +
                ", restaurant=" + restaurant.getName() +
                ", status='" + status.getDisplayName() + '\'' +
                ", total=" + String.format("%.2f ₽", finalTotal) + // ← РУБЛИ ЗДЕСЬ
                ", items=" + items.size() +
                '}';
    }
}