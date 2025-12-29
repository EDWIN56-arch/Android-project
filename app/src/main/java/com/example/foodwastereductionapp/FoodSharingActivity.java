package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FoodSharingActivity extends AppCompatActivity {

    private EditText foodNameEditText, locationEditText, expiryDateEditText, quantityEditText;
    private Spinner spinnerCategory, spinnerQuantityUnit;
    private Button addFoodButton;
    private RecyclerView recyclerView;
    private FoodSharingDatabaseHelper dbHelper;
    private RecyclerView.Adapter adapter;
    private RecyclerView.LayoutManager layoutManager;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_sharing);

        // Initialize views
        foodNameEditText = findViewById(R.id.editTextFoodName);
        quantityEditText = findViewById(R.id.editTextQuantity);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerQuantityUnit = findViewById(R.id.spinnerQuantityUnit);
        locationEditText = findViewById(R.id.editTextLocation);
        expiryDateEditText = findViewById(R.id.editTextExpiryDate);
        addFoodButton = findViewById(R.id.buttonAddFood);
        recyclerView = findViewById(R.id.food_items_list);
        drawerLayout = findViewById(R.id.drawer_layout);

        // Set up Toolbar and Navigation Drawer
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Handle navigation item clicks
        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_share_excess_food) {
                    startActivity(new Intent(FoodSharingActivity.this, ShareExcessFoodActivity.class));
                } else if (id == R.id.nav_request_shared_food) {
                    startActivity(new Intent(FoodSharingActivity.this, RequestSharedFoodActivity.class));
                } else if (id == R.id.nav_donation_tracker) {
                    startActivity(new Intent(FoodSharingActivity.this, DonationTrackerActivity.class));
                } else if (id == R.id.nav_community_food_challenge) {
                    startActivity(new Intent(FoodSharingActivity.this, CommunityFoodChallengeActivity.class));
                }
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }


        });

        // Set up RecyclerView
        layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Initialize database helper
        dbHelper = new FoodSharingDatabaseHelper(this);

        // Populate category spinner
        List<String> categories = Arrays.asList(
                "Bakery and Confectionery",
                "Beverages",
                "Dairy Products",
                "Fruits and Vegetables",
                "Grains and Cereals",
                "Legumes and Nuts",
                "Meat and Poultry",
                "Oils and Fats",
                "Seafood",
                "Snacks and Sweets"
        );
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Populate quantity unit spinner
        List<String> quantityUnits = Arrays.asList("kgs", "grms", "pcs", "Ltrs");
        ArrayAdapter<String> quantityAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, quantityUnits);
        quantityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerQuantityUnit.setAdapter(quantityAdapter);

        // Set up button to add food sharing record
        addFoodButton.setOnClickListener(v -> {
            String foodName = foodNameEditText.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            String quantityText = quantityEditText.getText().toString().trim();
            String quantityUnit = spinnerQuantityUnit.getSelectedItem().toString();
            String location = locationEditText.getText().toString().trim();
            String expiryDate = expiryDateEditText.getText().toString().trim();

            // Validate inputs
            if (foodName.isEmpty() || location.isEmpty() || expiryDate.isEmpty() || quantityText.isEmpty()) {
                Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validate expiry date
            if (!validateExpiryDate(expiryDate)) {
                return; // If date is invalid, stop the process
            }

            // Parse quantity as float
            float quantity;
            try {
                quantity = Float.parseFloat(quantityText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid quantity value", Toast.LENGTH_SHORT).show();
                return;
            }

            // Combine quantity with unit (e.g., "20.0kg")
            String quantityWithUnit = quantity + " " + quantityUnit;

            // Add food sharing record to the database
            dbHelper.addFoodSharing(foodName, category, quantityWithUnit, location, expiryDate, "Available", 1);
            Toast.makeText(this, "Food item added successfully!", Toast.LENGTH_SHORT).show();

            // Reload data into RecyclerView
            loadFoodSharingData();

            // Clear input fields
            clearInputFields();
        });

        // Load food sharing data when the activity starts
        loadFoodSharingData();
    }

    private void openShareExcessFoodActivity() {
        Intent intent = new Intent(this, ShareExcessFoodActivity.class);
        startActivity(intent);
    }

    private void openRequestSharedFoodActivity() {
        Intent intent = new Intent(this, RequestSharedFoodActivity.class);
        startActivity(intent);
    }

    private void openDonationTrackerActivity() {
        Intent intent = new Intent(this, DonationTrackerActivity.class);
        startActivity(intent);
    }

    private void openCommunityFoodChallengeActivity() {
        Intent intent = new Intent(this, CommunityFoodChallengeActivity.class);
        startActivity(intent);
    }

    private void clearInputFields() {
        foodNameEditText.setText("");
        quantityEditText.setText("");
        locationEditText.setText("");
        expiryDateEditText.setText("");
        spinnerCategory.setSelection(0);
        spinnerQuantityUnit.setSelection(0);
    }

    private boolean validateExpiryDate(String expiryDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        sdf.setLenient(false);

        try {
            sdf.parse(expiryDate);
            return true;
        } catch (ParseException e) {
            Toast.makeText(this, "Please enter a valid date in the format YYYY/MM/DD", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    private void loadFoodSharingData() {
        List<FoodSharingItem> foodSharingList = dbHelper.getAllAvailableFood();

        if (foodSharingList.size() > 0) {
            Collections.reverse(foodSharingList);
            adapter = new FoodSharingAdapter(foodSharingList, dbHelper);
            recyclerView.setAdapter(adapter);
        } else {
            Toast.makeText(this, "No available food sharing records", Toast.LENGTH_SHORT).show();
        }
    }
}
