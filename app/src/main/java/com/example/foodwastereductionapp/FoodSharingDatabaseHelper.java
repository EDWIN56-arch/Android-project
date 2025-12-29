package com.example.foodwastereductionapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class FoodSharingDatabaseHelper extends SQLiteOpenHelper {

    public static final String TABLE_FOOD_SHARING = "FoodSharing";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_FOOD_NAME = "food_name";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_QUANTITY = "quantity";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_EXPIRY_DATE = "expiry_date";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_USER_ID = "user_id";
    private static final String DATABASE_NAME = "foodSharingDB";
    private static final int DATABASE_VERSION = 2; // Incremented version for schema updates
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());

    public FoodSharingDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_FOOD_SHARING + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_FOOD_NAME + " TEXT, " +
                COLUMN_CATEGORY + " TEXT, " +
                COLUMN_QUANTITY + " TEXT, " +
                COLUMN_LOCATION + " TEXT, " +
                COLUMN_EXPIRY_DATE + " TEXT, " +
                COLUMN_STATUS + " TEXT, " +
                COLUMN_USER_ID + " INTEGER)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOOD_SHARING);
        onCreate(db);
    }

    public void addFoodSharing(String foodName, String category, String quantityWithUnit, String location, String expiryDate, String status, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FOOD_NAME, foodName);
        values.put(COLUMN_CATEGORY, category);
        values.put(COLUMN_QUANTITY, quantityWithUnit);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_EXPIRY_DATE, formatDateString(expiryDate));
        values.put(COLUMN_STATUS, status);
        values.put(COLUMN_USER_ID, userId);

        db.insert(TABLE_FOOD_SHARING, null, values);
        db.close();
    }

    public List<FoodSharingItem> getAllAvailableFood() {
        List<FoodSharingItem> availableFoodItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to fetch all available food items
        String query = "SELECT * FROM " + TABLE_FOOD_SHARING + " WHERE " + COLUMN_STATUS + " = 'Available'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                FoodSharingItem item = new FoodSharingItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        parseDateString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE))),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
                );
                availableFoodItems.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return availableFoodItems;
    }

    public List<FoodSharingItem> getAllSharedFood() {
        List<FoodSharingItem> sharedFoodItems = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Query to fetch all shared food items
        String query = "SELECT * FROM " + TABLE_FOOD_SHARING + " WHERE " + COLUMN_STATUS + " = 'Shared'";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                FoodSharingItem item = new FoodSharingItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                        parseDateString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE))),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
                );
                sharedFoodItems.add(item);
            } while (cursor.moveToNext());
            cursor.close();
        }

        db.close();
        return sharedFoodItems;
    }


    public void updateFoodStatus(int foodId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_STATUS, status);

        db.update(TABLE_FOOD_SHARING, values, COLUMN_ID + " = ?", new String[]{String.valueOf(foodId)});
        db.close();
    }

    public void deleteFoodItem(int foodId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FOOD_SHARING, COLUMN_ID + " = ?", new String[]{String.valueOf(foodId)});
        db.close();
    }

    public FoodSharingItem getFoodItemById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FOOD_SHARING, null, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            FoodSharingItem item = new FoodSharingItem(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FOOD_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUANTITY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                    parseDateString(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPIRY_DATE))),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
            );
            cursor.close();
            return item;
        }
        if (cursor != null) {
            cursor.close();
        }
        return null;
    }

    private String formatDateString(String dateStr) {
        try {
            Date date = dateFormat.parse(dateStr);
            return date != null ? dateFormat.format(date) : "";
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
    }

    private String parseDateString(String dateStr) {
        try {
            Date date = dateFormat.parse(dateStr);
            return date != null ? dateFormat.format(date) : "";
        } catch (ParseException e) {
            e.printStackTrace();
            return "";
        }
    }

    public void updateFoodItem(int id, String foodName, String category, String quantity, String location, String expiryDate) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_FOOD_NAME, foodName);
            values.put(COLUMN_CATEGORY, category);
            values.put(COLUMN_QUANTITY, quantity);
            values.put(COLUMN_LOCATION, location);
            values.put(COLUMN_EXPIRY_DATE, formatDateString(expiryDate));

            int rowsUpdated = db.update(TABLE_FOOD_SHARING, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
            if (rowsUpdated > 0) {
                System.out.println("Food item updated successfully for ID: " + id);
            } else {
                System.out.println("No food item found with ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }


}
