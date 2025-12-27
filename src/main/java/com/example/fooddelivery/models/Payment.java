package com.example.fooddelivery.models;

import java.time.LocalDateTime;

public abstract class Payment {
    protected String paymentId;
    protected double amount;
    protected LocalDateTime paymentDate;
    protected String status; // pending, completed, failed, refunded

    public Payment(String paymentId, double amount) {
        this.paymentId = validateId(paymentId);
        this.amount = validateAmount(amount);
        this.paymentDate = LocalDateTime.now();
        this.status = "pending";
    }

    private String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID cannot be null or empty");
        }
        return id.trim();
    }

    private double validateAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        return amount;
    }

    public abstract boolean processPayment();

    public String getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Payment{" +
                "id='" + paymentId + '\'' +
                ", amount=$" + amount +
                ", status='" + status + '\'' +
                ", date=" + paymentDate +
                '}';
    }
}