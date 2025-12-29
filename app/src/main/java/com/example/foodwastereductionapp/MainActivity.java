package com.example.foodwastereductionapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Create the notification channel
        createNotificationChannel();

        // Find the CardViews by their IDs
        CardView foodWasteTrackingCard = findViewById(R.id.card_food_waste_tracking);  // Ensure the correct ID
        CardView foodSharingCard = findViewById(R.id.card_food_sharing);  // Ensure the correct ID

        // Set OnClickListener for the Food Waste Tracking Card
        foodWasteTrackingCard.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(MainActivity.this, FoodWasteTrackingActivity.class);
                startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();  // Log the error
                Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Set OnClickListener for the Food Sharing Card
        foodSharingCard.setOnClickListener(v -> {
            // Intent to navigate to FoodSharingActivity
            Intent intent = new Intent(MainActivity.this, FoodSharingActivity.class);
            startActivity(intent);
        });
    }

    // Method to create the notification channel
    public void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "ExpirationChannel";
            String description = "Channel for food expiration reminders";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("ExpirationChannel", name, importance);
            channel.setDescription(description);

            // Register the channel with the system
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }
}
