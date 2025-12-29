package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class HomePageActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private SessionManager sessionManager;

    // Declare variables to store user information
    private String firstName, secondName, lastName, email, phone, password, confirmPassword, dob, gender;

    // Add CardView references for modules
    private CardView foodWasteTrackingCard, foodSharingCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page);

        // Initialize the SessionManager
        sessionManager = new SessionManager(this);

        // Get the user details passed from LoginActivity
        Intent intent = getIntent();
        firstName = intent.getStringExtra("FIRST_NAME");
        secondName = intent.getStringExtra("SECOND_NAME");
        lastName = intent.getStringExtra("LAST_NAME");
        email = intent.getStringExtra("EMAIL");
        phone = intent.getStringExtra("PHONE");
        password = intent.getStringExtra("PASSWORD");
        confirmPassword = intent.getStringExtra("CONFIRM_PASSWORD");
        dob = intent.getStringExtra("DOB");
        gender = intent.getStringExtra("GENDER");

        // Initialize and set up the Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize DrawerLayout and NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);

        // Set up ActionBarDrawerToggle for drawer toggle functionality
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Set up navigation item click handling
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(this);
        }

        // Initialize CardView references
        foodWasteTrackingCard = findViewById(R.id.card_food_waste_tracking);
        foodSharingCard = findViewById(R.id.card_food_sharing);

        // Set up click listeners for the cards
        foodWasteTrackingCard.setOnClickListener(v -> {
            try {
                Log.d("HomePageActivity", "Food Waste Tracking Card Clicked");
                Intent trackingIntent = new Intent(HomePageActivity.this, FoodWasteTrackingActivity.class);
                Log.d("HomePageActivity", "Starting FoodWasteTrackingActivity...");
                startActivity(trackingIntent);
            } catch (Exception e) {
                Log.e("HomePageActivity", "Error navigating to FoodWasteTrackingActivity", e);
            }
        });

        foodSharingCard.setOnClickListener(v -> {
            try {
                Log.d("HomePageActivity", "Food Sharing Card Clicked");
                Intent sharingIntent = new Intent(HomePageActivity.this, FoodSharingActivity.class);
                Log.d("HomePageActivity", "Starting FoodSharingActivity...");
                startActivity(sharingIntent);
            } catch (Exception e) {
                Log.e("HomePageActivity", "Error navigating to FoodSharingActivity", e);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Check if the session has expired
        if (sessionManager.isSessionExpired()) {
            sessionManager.logout();

            // Redirect to the login activity
            Intent intent = new Intent(HomePageActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Close HomePageActivity
        } else {
            // Update the last active time
            sessionManager.updateLastActive();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Update the last active time
        sessionManager.updateLastActive();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.nav_home) {
            Toast.makeText(this, "Home clicked", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_profile) {
            // Pass all user data to ProfileActivity
            Intent intent = new Intent(HomePageActivity.this, ProfileActivity.class);
            intent.putExtra("FIRST_NAME", firstName);
            intent.putExtra("SECOND_NAME", secondName);
            intent.putExtra("LAST_NAME", lastName);
            intent.putExtra("EMAIL", email);
            intent.putExtra("PHONE", phone);
            intent.putExtra("DOB", dob);
            intent.putExtra("GENDER", gender);
            startActivity(intent);
        } else if (itemId == R.id.nav_settings) {
            // Navigate to SettingsActivity
            Intent intent = new Intent(HomePageActivity.this, SettingsActivity.class);
            startActivity(intent);
        } else if (itemId == R.id.nav_logout) {
            // Handle logout
            Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show();

            // Clear session and redirect to LoginActivity
            sessionManager.logout();
            Intent intent = new Intent(HomePageActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Close HomePageActivity
        } else {
            Toast.makeText(this, "Unknown item clicked", Toast.LENGTH_SHORT).show();
        }

        // Close the navigation drawer after handling the item click
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}
