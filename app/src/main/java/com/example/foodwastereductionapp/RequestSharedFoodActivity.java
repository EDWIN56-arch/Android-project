package com.example.foodwastereductionapp;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class RequestSharedFoodActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodExcessAdapter adapter;
    private FoodSharingDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_shared_food);

        setTitle("Request Shared Food");

        // Initialize RecyclerView and set layout manager
        recyclerView = findViewById(R.id.recyclerViewSharedFood);

        // Load shared food items
        loadSharedFoodItems(this, recyclerView);
    }


    // Load Shared Food Items and Debug Issues
    public void loadSharedFoodItems(Context context, RecyclerView recyclerView) {
        // Use database helper to fetch data
        List<FoodSharingItem> sharedFoodItems = databaseHelper.getAllSharedFood();

        // Log the fetched data
        if (sharedFoodItems != null && !sharedFoodItems.isEmpty()) {
            Log.d("SharedFoodItems", "Fetched: " + sharedFoodItems);
        } else {
            Log.e("SharedFoodItems", "No items found!");
        }

        // Initialize and set the adapter
        adapter = new FoodExcessAdapter(context, sharedFoodItems, null);
        recyclerView.setAdapter(adapter);
    }

}
