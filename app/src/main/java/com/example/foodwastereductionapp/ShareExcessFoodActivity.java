package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ShareExcessFoodActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodExcessAdapter adapter;
    private FoodSharingDatabaseHelper databaseHelper;
    private Button shareExcessFoodButton;
    private boolean isShareModeEnabled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_excess_food);

        // Set up the toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            // Set the title
            getSupportActionBar().setTitle("Share Excess Food");

            // Enable the home button
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_home); // Custom home icon
        }

        // Initialize RecyclerView and set layout manager
        recyclerView = findViewById(R.id.recyclerViewFoodItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the database helper
        databaseHelper = new FoodSharingDatabaseHelper(this);

        // Initialize the button
        shareExcessFoodButton = findViewById(R.id.buttonShareExcessFood);

        // Load food-sharing items into the RecyclerView
        loadFoodItems();

        // Add click listener for the share button
        shareExcessFoodButton.setOnClickListener(v -> {
            // Toggle share mode
            isShareModeEnabled = !isShareModeEnabled;

            // Update adapter with share mode status
            adapter.setShareMode(isShareModeEnabled);

            // Update the button text dynamically
            String buttonText = isShareModeEnabled ? "Deactivate Share Mode" : "Activate Share Mode";
            shareExcessFoodButton.setText(buttonText);

            // Show a toast message
            String toastMessage = isShareModeEnabled ? "Share mode activated" : "Share mode deactivated";
            Toast.makeText(ShareExcessFoodActivity.this, toastMessage, Toast.LENGTH_SHORT).show();
        });
    }

    /**
     * Load food-sharing items from the database and set them into the RecyclerView adapter.
     */
    private void loadFoodItems() {
        // Fetch all food-sharing items from the database
        List<FoodSharingItem> foodSharingItems = databaseHelper.getAllAvailableFood();

        // Initialize the adapter and attach it to the RecyclerView
        adapter = new FoodExcessAdapter(this, foodSharingItems, new FoodExcessAdapter.OnFoodExcessActionListener() {
            @Override
            public void onMarkAsShared(FoodSharingItem foodItem) {
                // Launch ShareDetailsActivity and pass the food item details
                Intent intent = new Intent(ShareExcessFoodActivity.this, ShareDetailsActivity.class);
                intent.putExtra("food_item_id", foodItem.getId());
                intent.putExtra("food_item_name", foodItem.getName());
                intent.putExtra("food_item_quantity", foodItem.getQuantity());
                startActivity(intent);
            }

            @Override
            public void onDelete(FoodSharingItem foodItem) {
                // Delete the food item from the database
                databaseHelper.deleteFoodItem(foodItem.getId());
                Toast.makeText(ShareExcessFoodActivity.this, "Food Item Deleted", Toast.LENGTH_SHORT).show();

                // Refresh the RecyclerView with updated data
                loadFoodItems();
            }
        });
        recyclerView.setAdapter(adapter);
    }

    // Handle the home button click
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Navigate to the desired activity or close the current one
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
