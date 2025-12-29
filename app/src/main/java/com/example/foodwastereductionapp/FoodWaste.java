package com.example.foodwastereductionapp;

// FoodWaste.java
public class FoodWaste {

    private final String foodName;
    private final String category;
    private final float quantity;
    private final String reason;
    private final String date;

    public FoodWaste(String foodName, String category, float quantity, String reason, String date) {
        this.foodName = foodName;
        this.category = category;
        this.quantity = quantity;
        this.reason = reason;
        this.date = date;
    }

    public String getFoodName() {
        return foodName;
    }

    public String getCategory() {
        return category;
    }

    public float getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getDate() {
        return date;
    }
}
