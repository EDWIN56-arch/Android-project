package com.example.foodwastereductionapp;


import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class AccountSettingsActivity extends AppCompatActivity {

    private Switch themeSwitch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved theme
        applyTheme();

        setContentView(R.layout.activity_account_settings);

        // Initialize UI elements
        themeSwitch = findViewById(R.id.switch_theme);

        // Set up theme switch
        boolean isDarkMode = getSharedPreferences("AppPreferences", MODE_PRIVATE)
                .getBoolean("DarkMode", false);
        themeSwitch.setChecked(isDarkMode);

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = getSharedPreferences("AppPreferences", MODE_PRIVATE).edit();
            editor.putBoolean("DarkMode", isChecked);
            editor.apply();
            // Apply theme immediately
            AppCompatDelegate.setDefaultNightMode(isChecked ?
                    AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        // Handle Delete Account
        findViewById(R.id.btn_delete_account).setOnClickListener(view -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Account")
                    .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> deleteAccount())
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void applyTheme() {
        boolean isDarkMode = getSharedPreferences("AppPreferences", MODE_PRIVATE)
                .getBoolean("DarkMode", false);
        AppCompatDelegate.setDefaultNightMode(isDarkMode ?
                AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    private void deleteAccount() {
        // Assuming you have a DatabaseHelper class for database operations
        DatabaseHelper databaseHelper = new DatabaseHelper(this);

        // Replace "user@example.com" with the logged-in user's email
        String loggedInUserEmail = "user@example.com";

        boolean isDeleted = databaseHelper.deleteUser(loggedInUserEmail);
        if (isDeleted) {
            Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show();

            // Redirect to Login screen or close app
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Error deleting account. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
