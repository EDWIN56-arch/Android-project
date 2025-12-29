package com.example.foodwastereductionapp;

public class FoodExcessItem {
    private final int id;
    private final String foodName;
    private final String category;
    private final String quantityWithUnit;
    private final String location;
    private final String expiryDate;
    private final String status;

    public FoodExcessItem(int id, String foodName, String category, String quantityWithUnit, String location, String expiryDate, String status) {
        this.id = id;
        this.foodName = foodName;
        this.category = category;
        this.quantityWithUnit = quantityWithUnit;
        this.location = location;
        this.expiryDate = expiryDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getCategory() {
        return category;
    }

    public String getQuantityWithUnit() {
        return quantityWithUnit;
    }

    public String getLocation() {
        return location;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getStatus() {
        return status;
    }
}
