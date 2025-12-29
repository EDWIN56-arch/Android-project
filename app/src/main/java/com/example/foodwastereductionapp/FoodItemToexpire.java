package com.example.foodwastereductionapp;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FoodItemToexpire implements Comparable<FoodItemToexpire> {
    private String name;
    private String expirationDate; // Stored as String in yyyy/MM/dd format

    // Constructor
    public FoodItemToexpire(String name, String expirationDate) {
        this.name = name;
        setExpirationDate(expirationDate); // Use setter to validate date
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name : "Unknown"; // Avoid null names
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        try {
            // Parse the date from the string
            Date date = dateFormat.parse(expirationDate);
            // Reformat it back to a string
            this.expirationDate = dateFormat.format(date);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use yyyy/MM/dd.");
        }
    }


    // toString method for easy debugging
    @Override
    public String toString() {
        return "FoodItemToexpire{" +
                "name='" + name + '\'' +
                ", expirationDate='" + expirationDate + '\'' +
                '}';
    }

    // Compare by expiration date
    @Override
    public int compareTo(FoodItemToexpire other) {
        return this.expirationDate.compareTo(other.expirationDate);
    }

    // Convert expiration date to Date object for advanced operations
    public Date getExpirationDateAsDate() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
        return sdf.parse(expirationDate);
    }

    // Format expiration date into a readable string (e.g., 2025/02/24 -> February 24, 2025)
    public String getFormattedExpirationDate() {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy/MM/dd");
            SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM dd, yyyy");
            Date date = inputFormat.parse(expirationDate);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return "Invalid Date";
        }
    }
}
