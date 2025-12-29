package com.example.foodwastereductionapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Table and column names for Users
    public static final String TABLE_USER = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_FIRST_NAME = "first_name";
    public static final String COLUMN_SECOND_NAME = "second_name";
    public static final String COLUMN_LAST_NAME = "last_name";
    public static final String COLUMN_PHONE = "phone";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PASSWORD = "password";
    public static final String COLUMN_DATE_OF_BIRTH = "date_of_birth";
    public static final String COLUMN_GENDER = "gender";
    // Database name and version
    private static final String DATABASE_NAME = "FoodWasteDatabase.db";  // Define the database name
    private static final int DATABASE_VERSION = 3; // Incremented version for table upgrade

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table with additional fields
        String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FIRST_NAME + " TEXT, "
                + COLUMN_SECOND_NAME + " TEXT, "
                + COLUMN_LAST_NAME + " TEXT, "
                + COLUMN_PHONE + " TEXT, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_PASSWORD + " TEXT, "
                + COLUMN_DATE_OF_BIRTH + " TEXT, "
                + COLUMN_GENDER + " TEXT)";
        db.execSQL(CREATE_USER_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop the older versions of tables and recreate them
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // Method to check user credentials
    public boolean checkUserCredentials(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_EMAIL + " = ? AND " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = null;
        boolean isValid = false;
        try {
            // Trim any spaces from the username and password
            username = username.trim();
            password = password.trim();

            cursor = db.rawQuery(query, new String[]{username, password});
            // Check if the user exists in the database
            isValid = cursor.moveToFirst();

            Log.d("LoginAttempt", "Query executed: " + query);
            Log.d("LoginAttempt", "Credentials - Email: " + username + ", Password: " + password);

        } catch (Exception e) {
            Log.e("DatabaseError", "Error checking user credentials", e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return isValid;
    }

    // DatabaseHelper.java
    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("password", newPassword); // Replace "password" with your actual column name
        int rowsAffected = db.update("users", contentValues, "email = ?", new String[]{email}); // Replace "users" with your table name
        return rowsAffected > 0; // Return true if the password was successfully updated
    }


    // Method to get user details by email
    public UserActivity getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor != null && cursor.moveToFirst()) {
            int firstNameIndex = cursor.getColumnIndex(COLUMN_FIRST_NAME);
            int secondNameIndex = cursor.getColumnIndex(COLUMN_SECOND_NAME);
            int lastNameIndex = cursor.getColumnIndex(COLUMN_LAST_NAME);
            int phoneIndex = cursor.getColumnIndex(COLUMN_PHONE);
            int emailIndex = cursor.getColumnIndex(COLUMN_EMAIL); // Add email index
            int dobIndex = cursor.getColumnIndex(COLUMN_DATE_OF_BIRTH);
            int genderIndex = cursor.getColumnIndex(COLUMN_GENDER);


            if (firstNameIndex >= 0 && secondNameIndex >= 0 && lastNameIndex >= 0 &&
                    phoneIndex >= 0 && dobIndex >= 0 && genderIndex >= 0 && emailIndex >= 0) {

                String firstName = cursor.getString(firstNameIndex);
                String secondName = cursor.getString(secondNameIndex);
                String lastName = cursor.getString(lastNameIndex);
                String phone = cursor.getString(phoneIndex);
                String userEmail = cursor.getString(emailIndex); // Fetch email from cursor
                String dob = cursor.getString(dobIndex);
                String gender = cursor.getString(genderIndex);


                cursor.close();

                return new UserActivity(firstName, secondName, lastName, phone, userEmail, dob, gender);
            } else {
                cursor.close();
                return null;
            }
        } else {
            cursor.close();
            return null;
        }
    }


    // Method to check if the username (email) already exists
    public boolean checkUsernameExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    // Add a user to the database
    public long addUser(String firstName, String secondName, String lastName, String phone, String email, String password, String dob, String gender) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FIRST_NAME, firstName);
        values.put(COLUMN_SECOND_NAME, secondName);
        values.put(COLUMN_LAST_NAME, lastName);
        values.put(COLUMN_PHONE, phone);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);
        values.put(COLUMN_DATE_OF_BIRTH, dob);
        values.put(COLUMN_GENDER, gender);

        long id = db.insert(TABLE_USER, null, values);
        db.close();
        return id;
    }

    public boolean updateUserProfile(String email, String firstName, String secondName, String lastName, String phone, String dob, String gender) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("first_name", firstName);
        contentValues.put("second_name", secondName);
        contentValues.put("last_name", lastName);
        contentValues.put("phone", phone);
        contentValues.put("dob", dob);
        contentValues.put("gender", gender);

        // Update the profile where email matches
        int result = db.update("user_table", contentValues, "email = ?", new String[]{email});

        // Check if the update was successful
        return result > 0;
    }

    public boolean deleteUser(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete("users", "email = ?", new String[]{email});
        db.close();
        return rowsDeleted > 0;
    }


}
