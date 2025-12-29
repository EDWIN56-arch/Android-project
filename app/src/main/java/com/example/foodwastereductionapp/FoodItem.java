package com.example.foodwastereductionapp;

import android.os.Parcel;
import android.os.Parcelable;

public class FoodItem implements Parcelable {
    public static final Creator<FoodItem> CREATOR = new Creator<FoodItem>() {
        @Override
        public FoodItem createFromParcel(Parcel in) {
            return new FoodItem(in);
        }

        @Override
        public FoodItem[] newArray(int size) {
            return new FoodItem[size];
        }
    };
    private int id;
    private String name;
    private String manufactureDate;
    private String expirationDate;
    private float quantity;
    private String unit;
    private String description;

    // Constructor with ID
    public FoodItem(int id, String name, String manufactureDate, String expirationDate, float quantity, String unit, String description) {
        this.id = id;
        this.name = name;
        this.manufactureDate = manufactureDate;
        this.expirationDate = expirationDate;
        this.quantity = quantity;
        this.unit = unit;
        this.description = description;
    }

    // Constructor without ID
    public FoodItem(String name, String manufactureDate, String expirationDate, float quantity, String unit, String description) {
        this.name = name;
        this.manufactureDate = manufactureDate;
        this.expirationDate = expirationDate;
        this.quantity = quantity;
        this.unit = unit;
        this.description = description;
    }

    // Parcelable implementation
    protected FoodItem(Parcel in) {
        id = in.readInt();
        name = in.readString();
        manufactureDate = in.readString();
        expirationDate = in.readString();
        quantity = in.readFloat();
        unit = in.readString();
        description = in.readString();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(String manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    public float getQuantity() {
        return quantity;
    }

    public void setQuantity(float quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // Method to get quantity with unit
    public String getQuantityWithUnit() {
        return quantity + " " + unit;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(name);
        dest.writeString(manufactureDate);
        dest.writeString(expirationDate);
        dest.writeFloat(quantity);
        dest.writeString(unit);
        dest.writeString(description);
    }
}
