package com.example.foodwastereductionapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FoodWasteDatabaseHelper extends SQLiteOpenHelper {

    // Table: food_items
    public static final String TABLE_ITEMS = "food_items";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_MANUFACTURE_DATE = "manufacture_date";
    public static final String COLUMN_EXPIRATION_DATE = "expiration_date";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_UNIT = "unit";
    public static final String COLUMN_DESCRIPTION = "description";
    private static final String DATABASE_NAME = "FoodWasteTracker.db";
    private static final int DATABASE_VERSION = 5;
    private static final String DATE_FORMAT = "yyyy/MM/dd"; // Desired date format

    public FoodWasteDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create food_items table
        String CREATE_ITEMS_TABLE = "CREATE TABLE " + TABLE_ITEMS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT NOT NULL, " +
                COLUMN_MANUFACTURE_DATE + " TEXT, " +
                COLUMN_EXPIRATION_DATE + " TEXT, " +
                COLUMN_QUANTITY + " REAL DEFAULT 0, " +
                COLUMN_UNIT + " TEXT, " +
                COLUMN_DESCRIPTION + " TEXT)";
        db.execSQL(CREATE_ITEMS_TABLE);

        Log.d("Database", "Tables created successfully.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.d("Database", "Upgrading database from version " + oldVersion + " to " + newVersion);

        // Drop old table if it exists and recreate it
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    // Format date to "yyyy/MM/dd"
    private String formatDate(String date) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
            Date parsedDate = inputFormat.parse(date);
            return outputFormat.format(parsedDate);
        } catch (ParseException e) {
            Log.e("Database", "Date parsing error: " + e.getMessage());
            return null;
        }
    }

    // Validate date format
    private boolean isValidDate(String date) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        inputFormat.setLenient(false);
        try {
            inputFormat.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    // Insert into food_items table
    public boolean insertFoodItem(String name, String manufactureDate, String expirationDate, float quantity, String unit, String description) {
        if (!isValidDate(manufactureDate) || !isValidDate(expirationDate)) {
            Log.e("Database", "Invalid date format. Please use yyyy/MM/dd.");
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        String formattedManufactureDate = formatDate(manufactureDate);
        String formattedExpirationDate = formatDate(expirationDate);

        if (formattedManufactureDate == null || formattedExpirationDate == null) {
            Log.e("Database", "Failed to insert food item due to invalid date formatting.");
            return false;
        }

        values.put(COLUMN_NAME, name);
        values.put(COLUMN_MANUFACTURE_DATE, formattedManufactureDate);
        values.put(COLUMN_EXPIRATION_DATE, formattedExpirationDate);
        values.put(COLUMN_QUANTITY, quantity);
        values.put(COLUMN_UNIT, unit);
        values.put(COLUMN_DESCRIPTION, description);

        long result = db.insert(TABLE_ITEMS, null, values);
        db.close();
        return result != -1;
    }

    // Retrieve all items from food_items table
    public Cursor getAllFoodItems() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " ORDER BY id DESC", null);
    }

    // Retrieve individual food item from cursor
    public FoodItem getFoodItemFromCursor(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String manufactureDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MANUFACTURE_DATE));
        String expirationDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRATION_DATE));
        float quantity = cursor.getFloat(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY));
        String unit = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_UNIT));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));

        return new FoodItem(id, name, manufactureDate, expirationDate, quantity, unit, description);
    }

    // Method to query for food items nearing expiration within 3 days
    public List<FoodItem> getExpiringItems() {
        List<FoodItem> expiringItems = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_ITEMS +
                " WHERE " + COLUMN_EXPIRATION_DATE + " <= date('now', '+3 days')";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    expiringItems.add(getFoodItemFromCursor(cursor));
                }
            } finally {
                cursor.close();
            }
        }
        Log.d("Database", "Expiring items count: " + expiringItems.size());
        return expiringItems;
    }
}
