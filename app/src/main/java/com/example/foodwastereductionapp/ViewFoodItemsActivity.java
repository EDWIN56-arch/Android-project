package com.example.foodwastereductionapp;

import android.database.Cursor;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ViewFoodItemsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodItemAdapter adapter;
    private ArrayList<FoodItem> foodItemsList;
    private FoodWasteDatabaseHelper databaseHelper; // Correct type

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_food_items);

        recyclerView = findViewById(R.id.recyclerViewFoodItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        databaseHelper = new FoodWasteDatabaseHelper(this); // Use the correct database helper
        foodItemsList = new ArrayList<>();

        // Fetch data from the database
        Cursor cursor = databaseHelper.getAllFoodItems();
        if (cursor.moveToFirst()) {
            do {
                FoodItem item = new FoodItem(
                        cursor.getInt(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_MANUFACTURE_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_EXPIRATION_DATE)),
                        cursor.getFloat(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_QUANTITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_UNIT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(FoodWasteDatabaseHelper.COLUMN_DESCRIPTION))
                );
                foodItemsList.add(item);
            } while (cursor.moveToNext());
        }
        cursor.close();

        adapter = new FoodItemAdapter(foodItemsList);
        recyclerView.setAdapter(adapter);
    }
}
