package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Set click listeners for each option
        findViewById(R.id.tv_profile_update).setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, ProfileUpdateActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.tv_account_settings).setOnClickListener(v -> {
            // Navigate to AccountSettingsActivity (create this activity if needed)
            Intent intent = new Intent(SettingsActivity.this, AccountSettingsActivity.class);
            startActivity(intent);
        });
    }
}
