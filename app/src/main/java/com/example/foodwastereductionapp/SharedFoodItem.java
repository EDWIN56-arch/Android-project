package com.example.foodwastereductionapp;

public class SharedFoodItem {
    private String name;
    private String expirationDate;
    private String description;

    // Constructor, getters and setters

    public SharedFoodItem(String name, String expirationDate, String description) {
        this.name = name;
        this.expirationDate = expirationDate;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
