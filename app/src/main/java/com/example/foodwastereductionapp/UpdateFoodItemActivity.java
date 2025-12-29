package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateFoodItemActivity extends AppCompatActivity {

    private EditText editTextFoodName, editTextCategory, editTextQuantity, editTextLocation, editTextExpiryDate;
    private Button buttonUpdate, buttonCancel;
    private FoodSharingDatabaseHelper dbHelper;
    private int foodItemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_food_item);

        // Initialize UI elements
        editTextFoodName = findViewById(R.id.editTextFoodName);
        editTextCategory = findViewById(R.id.editTextCategory);
        editTextQuantity = findViewById(R.id.editTextQuantity);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextExpiryDate = findViewById(R.id.editTextExpiryDate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonCancel = findViewById(R.id.buttonCancel);

        // Initialize database helper
        dbHelper = new FoodSharingDatabaseHelper(this);

        // Retrieve food item ID from the intent
        Intent intent = getIntent();
        foodItemId = intent.getIntExtra("FOOD_ITEM_ID", -1);

        if (foodItemId != -1) {
            loadFoodItemDetails(foodItemId);
        } else {
            Toast.makeText(this, "Invalid Food Item ID", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Set button listeners
        buttonUpdate.setOnClickListener(v -> updateFoodItem());
        buttonCancel.setOnClickListener(v -> finish());
    }

    private void loadFoodItemDetails(int id) {
        FoodSharingItem item = dbHelper.getFoodItemById(id);
        if (item != null) {
            editTextFoodName.setText(item.getFoodName());
            editTextCategory.setText(item.getCategory());
            editTextQuantity.setText(item.getQuantityWithUnit());
            editTextLocation.setText(item.getLocation());
            editTextExpiryDate.setText(item.getExpiryDate());
        } else {
            Toast.makeText(this, "Food Item not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateFoodItem() {
        String foodName = editTextFoodName.getText().toString();
        String category = editTextCategory.getText().toString();
        String quantity = editTextQuantity.getText().toString();
        String location = editTextLocation.getText().toString();
        String expiryDate = editTextExpiryDate.getText().toString();

        if (foodName.isEmpty() || category.isEmpty() || quantity.isEmpty() || location.isEmpty() || expiryDate.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        dbHelper.updateFoodItem(foodItemId, foodName, category, quantity, location, expiryDate);
        Toast.makeText(this, "Food Item updated successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}

