package com.example.foodwastereductionapp;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class ExpiringItemsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodItemAdapter adapter;

    @Override
    @SuppressWarnings("deprecation")  // Apply the annotation at method level
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expiring_items);

        recyclerView = findViewById(R.id.recycler_view_expiring_items);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<FoodItem> expiringItems = null;

        // Check API level and use the appropriate method
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            // For API level below Tiramisu (33), use the deprecated method
            expiringItems = getIntent().getParcelableArrayListExtra("expiring_items");
        } else {
            // For API level 33 and above, use the newer method
            expiringItems = getIntent().getParcelableArrayListExtra("expiring_items", FoodItem.class);
        }

        if (expiringItems != null) {
            Log.d("ExpiringItems", "Received " + expiringItems.size() + " items.");

            // Log the details of each item
            for (FoodItem item : expiringItems) {
                Log.d("ExpiringItems", "Food item: " + item.getName() + ", Expiration Date: " + item.getExpirationDate());
            }

            // Filter food items nearing expiration
            ArrayList<FoodItem> expiringSoon = filterExpiringItems(expiringItems);

            if (expiringSoon.isEmpty()) {
                // If no items are nearing expiration
                showNoItemsMessage();
            } else {
                // Log filtered items
                Log.d("ExpiringItems", "Found " + expiringSoon.size() + " items expiring soon.");

                // Display the filtered items in the RecyclerView
                adapter = new FoodItemAdapter(expiringSoon);
                recyclerView.setAdapter(adapter);
            }
        } else {
            Log.d("ExpiringItems", "No expiring items passed.");
        }
    }

    // Method to filter items nearing expiration (e.g., within the next 4 days)
    private ArrayList<FoodItem> filterExpiringItems(ArrayList<FoodItem> foodItems) {
        ArrayList<FoodItem> expiringSoon = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy"); // Assuming format MM/dd/yyyy

        for (FoodItem item : foodItems) {
            try {
                Log.d("ExpiringItems", "Checking item: " + item.getName() + " with expiration date: " + item.getExpirationDate());

                Date expirationDate = sdf.parse(item.getExpirationDate());
                Date currentDate = new Date();

                // Set time fields to 0 (midnight)
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(currentDate);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                currentDate = calendar.getTime();

                calendar.setTime(expirationDate);
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                expirationDate = calendar.getTime();

                // Log both dates after formatting to ensure accuracy
                Log.d("ExpiringItems", "Formatted Expiration Date: " + expirationDate);
                Log.d("ExpiringItems", "Current Date: " + currentDate);

                long timeDifference = expirationDate.getTime() - currentDate.getTime();
                long daysUntilExpiration = timeDifference / (1000 * 60 * 60 * 24); // Convert milliseconds to days

                Log.d("ExpiringItems", "Days until expiration: " + daysUntilExpiration);

                // Only add items that expire in 4 days or less
                if (daysUntilExpiration <= 4 && daysUntilExpiration >= 0) {
                    expiringSoon.add(item);
                }

            } catch (ParseException e) {
                Log.e("ExpiringItems", "Error parsing expiration date for item: " + item.getName(), e);
            }
        }

        Log.d("ExpiringItems", "Total expiring soon: " + expiringSoon.size());
        return expiringSoon;
    }

    // Show message when no items are expiring soon
    private void showNoItemsMessage() {
        // You can show a message using a Toast or a TextView
        // For example:
        Toast.makeText(this, "No items are nearing expiration", Toast.LENGTH_SHORT).show();
    }
}
