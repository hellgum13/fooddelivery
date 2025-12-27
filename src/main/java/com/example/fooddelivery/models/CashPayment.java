package com.example.fooddelivery.models;

public class CashPayment extends Payment {
    private double cashGiven;
    private double change;

    public CashPayment(String paymentId, double amount, double cashGiven) {
        super(paymentId, amount);
        this.cashGiven = validateCashGiven(cashGiven);
        this.change = calculateChange();
    }

    private double validateCashGiven(double cash) {
        if (cash < amount) {
            throw new IllegalArgumentException("Insufficient cash given");
        }
        return cash;
    }

    private double calculateChange() {
        return cashGiven - amount;
    }

    @Override
    public boolean processPayment() {
        System.out.println("Cash payment received: $" + cashGiven + " (change: $" + change + ")");
        setStatus("completed");
        return true;
    }

    public double getCashGiven() { return cashGiven; }
    public double getChange() { return change; }

    @Override
    public String toString() {
        return "CashPayment{" + super.toString() +
                ", cashGiven=$" + cashGiven +
                ", change=$" + change +
                '}';
    }
}