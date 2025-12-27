package com.example.fooddelivery.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Customer extends User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String address;
    private LocalDateTime registrationDate;
    private List<Order> orderHistory;
    private double totalSpent;

    public Customer(String id, String name, String phone, String email, String login, String password, String address) {
        super(id, name, phone, email, login, password, UserRole.CUSTOMER);
        this.address = validateAddress(address);
        this.registrationDate = LocalDateTime.now();
        this.orderHistory = new ArrayList<>();
        this.totalSpent = 0.0;
    }

    private String validateAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be null or empty");
        }
        return address.trim();
    }

    public void addOrder(Order order) {
        if (order != null) {
            orderHistory.add(order);
            totalSpent += order.getTotalAmount();
        }
    }

    public void removeOrder(Order order) {
        if (orderHistory.remove(order)) {
            totalSpent -= order.getTotalAmount();
        }
    }

    public Order findOrderById(String orderId) {
        return orderHistory.stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElse(null);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderHistory.stream()
                .filter(o -> o.getStatus() == status)
                .toList();
    }

    public double calculateAverageOrderValue() {
        if (orderHistory.isEmpty()) return 0.0;
        return totalSpent / orderHistory.size();
    }

    public int getTotalOrdersCount() {
        return orderHistory.size();
    }

    // Геттеры и сеттеры
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = validateAddress(address); }
    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public List<Order> getOrderHistory() { return new ArrayList<>(orderHistory); }
    public double getTotalSpent() { return totalSpent; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        Customer customer = (Customer) o;
        return Double.compare(customer.totalSpent, totalSpent) == 0 &&
                Objects.equals(address, customer.address) &&
                Objects.equals(registrationDate, customer.registrationDate) &&
                Objects.equals(orderHistory, customer.orderHistory) &&
                super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), address, registrationDate, orderHistory, totalSpent);
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", totalSpent=" + totalSpent +
                ", orders=" + orderHistory.size() +
                '}';
    }
}