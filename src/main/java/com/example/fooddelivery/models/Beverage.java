package com.example.fooddelivery.models;

public class Beverage extends MenuItem {
    private String size; // small, medium, large
    private boolean isAlcoholic;

    public Beverage(String id, String name, double price, String size, boolean isAlcoholic, String description) {
        super(id, name, price, "Beverage", true);
        this.size = size != null ? size : "Medium";
        this.isAlcoholic = isAlcoholic;
    }

    public String getSize() { return size; }
    public boolean isAlcoholic() { return isAlcoholic; }

    @Override
    public String toString() {
        return super.toString() + ", size=" + size + ", alcoholic=" + isAlcoholic;
    }
}