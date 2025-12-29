package com.example.foodwastereductionapp;

import android.os.Parcel;
import android.os.Parcelable;

public class FoodSharingItem implements Parcelable {

    public static final Creator<FoodSharingItem> CREATOR = new Creator<FoodSharingItem>() {
        @Override
        public FoodSharingItem createFromParcel(Parcel in) {
            return new FoodSharingItem(in);
        }

        @Override
        public FoodSharingItem[] newArray(int size) {
            return new FoodSharingItem[size];
        }
    };
    private int id;
    private String foodName;
    private String category;
    private String quantityWithUnit;
    private String location;
    private String expiryDate;
    private String status;
    private int userId;

    public FoodSharingItem(int id, String foodName, String category, String quantityWithUnit, String location, String expiryDate, String status, int userId) {
        this.id = id;
        this.foodName = foodName;
        this.category = category;
        this.quantityWithUnit = quantityWithUnit;
        this.location = location;
        this.expiryDate = expiryDate;
        this.status = status;
        this.userId = userId;
    }

    // Parcelable implementation
    protected FoodSharingItem(Parcel in) {
        id = in.readInt();
        foodName = in.readString();
        category = in.readString();
        quantityWithUnit = in.readString();
        location = in.readString();
        expiryDate = in.readString();
        status = in.readString();
        userId = in.readInt();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(foodName);
        dest.writeString(category);
        dest.writeString(quantityWithUnit);
        dest.writeString(location);
        dest.writeString(expiryDate);
        dest.writeString(status);
        dest.writeInt(userId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getters
    public int getId() {
        return id;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getName() { // New Method
        return getFoodName();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getQuantityWithUnit() {
        return quantityWithUnit;
    }

    public void setQuantityWithUnit(String quantityWithUnit) {
        this.quantityWithUnit = quantityWithUnit;
    }

    public String getQuantity() { // New Method
        // Extract and return only the numeric part of quantityWithUnit if applicable
        if (quantityWithUnit != null && quantityWithUnit.matches("\\d+.*")) {
            return quantityWithUnit.split(" ")[0]; // Assumes format like "10 kg"
        }
        return quantityWithUnit; // Return the full string if no numeric part is found
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
