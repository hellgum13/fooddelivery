package com.example.fooddelivery.models;

public class CreditCardPayment extends Payment {
    private String cardNumber;
    private String cvv;
    private String expiryDate; // MM/YY

    public CreditCardPayment(String paymentId, double amount, String cardNumber, String cvv, String expiryDate) {
        super(paymentId, amount);
        this.cardNumber = validateCardNumber(cardNumber);
        this.cvv = validateCVV(cvv);
        this.expiryDate = validateExpiryDate(expiryDate);
    }

    private String validateCardNumber(String number) {
        if (number == null || !number.matches("\\d{13,19}")) {
            throw new IllegalArgumentException("Invalid credit card number");
        }
        return number;
    }

    private String validateCVV(String cvv) {
        if (cvv == null || !cvv.matches("\\d{3,4}")) {
            throw new IllegalArgumentException("Invalid CVV");
        }
        return cvv;
    }

    private String validateExpiryDate(String date) {
        if (date == null || !date.matches("\\d{2}/\\d{2}")) {
            throw new IllegalArgumentException("Invalid expiry date format (MM/YY)");
        }
        return date;
    }

    @Override
    public boolean processPayment() {
        // Имитация процессинга
        System.out.println("Processing credit card payment: " + cardNumber.substring(0, 4) + "****" + cardNumber.substring(cardNumber.length()-4));
        setStatus("completed");
        return true;
    }

    public String getCardNumber() { return cardNumber; }
    public String getCvv() { return cvv; }
    public String getExpiryDate() { return expiryDate; }

    @Override
    public String toString() {
        return "CreditCardPayment{" + super.toString() +
                ", card=****" + cardNumber.substring(cardNumber.length()-4) +
                ", expiry=" + expiryDate +
                '}';
    }
}