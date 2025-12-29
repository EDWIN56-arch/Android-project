package com.example.foodwastereductionapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.material.navigation.NavigationView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class FoodWasteTrackingActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String DATE_FORMAT = "yyyy/MM/dd";
    private DrawerLayout drawerLayout;
    private RecyclerView foodItemsRecyclerView;
    private FoodWasteDatabaseHelper dbHelper;
    private FoodItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_waste_tracking);

        // Initialize UI components
        drawerLayout = findViewById(R.id.drawer_layout);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.navigation_open, R.string.navigation_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this);

        foodItemsRecyclerView = findViewById(R.id.food_items_list);
        foodItemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new FoodWasteDatabaseHelper(this);
        loadFoodItems();

        createNotificationChannel();

        Button addFoodButton = findViewById(R.id.add_food_button);
        addFoodButton.setOnClickListener(v -> addFoodItem());

        Button viewAddedItemsButton = findViewById(R.id.viewAddedItemsButton);
        viewAddedItemsButton.setOnClickListener(v -> {
            Intent intent = new Intent(FoodWasteTrackingActivity.this, ViewAddedItemsActivity.class);
            startActivity(intent);
        });

        scheduleCheckExpiringItemsWorker(this);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_food_storage_tips) {
            Intent intent = new Intent(this, FoodStorageTipsActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.nav_notifications) {
            Intent notificationsIntent = new Intent(this, ToExpireActivity.class);
            startActivity(notificationsIntent);
            return true;
        } else {
            Toast.makeText(this, "Option selected", Toast.LENGTH_SHORT).show();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return false;
    }


    private void addFoodItem() {
        EditText foodNameEditText = findViewById(R.id.editTextFoodName);
        EditText manufactureDateEditText = findViewById(R.id.manufacture_date_edit_text);
        EditText expirationDateEditText = findViewById(R.id.expiration_date_edit_text);
        EditText quantityEditText = findViewById(R.id.quantity_edit_text);
        Spinner quantityUnitSpinner = findViewById(R.id.quantity_unit_spinner);
        EditText descriptionEditText = findViewById(R.id.food_description_edit_text);

        String foodName = foodNameEditText.getText().toString().trim();
        String manufactureDate = manufactureDateEditText.getText().toString().trim();
        String expirationDate = expirationDateEditText.getText().toString().trim();
        String quantityText = quantityEditText.getText().toString().trim();
        String unit = (String) quantityUnitSpinner.getSelectedItem();
        String description = descriptionEditText.getText().toString().trim();

        if (foodName.isEmpty() || manufactureDate.isEmpty() || expirationDate.isEmpty() || quantityText.isEmpty()) {
            Toast.makeText(this, "Please fill all the fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidDate(manufactureDate) || !isValidDate(expirationDate)) {
            Toast.makeText(this, "Invalid date format. Use yyyy/MM/dd.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float quantity = Float.parseFloat(quantityText);
            boolean isInserted = dbHelper.insertFoodItem(foodName, manufactureDate, expirationDate, quantity, unit, description);

            if (isInserted) {
                Toast.makeText(this, "Food item added successfully!", Toast.LENGTH_SHORT).show();
                loadFoodItems();

                // Clear input fields after successful insertion
                foodNameEditText.setText("");
                manufactureDateEditText.setText("");
                expirationDateEditText.setText("");
                quantityEditText.setText("");
                quantityUnitSpinner.setSelection(0);
                descriptionEditText.setText("");
            } else {
                Toast.makeText(this, "Failed to add food item.", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid quantity format.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidDate(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT, Locale.getDefault());
        sdf.setLenient(false);
        try {
            sdf.parse(date);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    private void loadFoodItems() {
        List<FoodItem> foodItems = new ArrayList<>();
        Cursor cursor = dbHelper.getAllFoodItems();
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    foodItems.add(new FoodItem(
                            cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                            cursor.getString(cursor.getColumnIndexOrThrow("name")),
                            cursor.getString(cursor.getColumnIndexOrThrow("manufacture_date")),
                            cursor.getString(cursor.getColumnIndexOrThrow("expiration_date")),
                            cursor.getFloat(cursor.getColumnIndexOrThrow("quantity")),
                            cursor.getString(cursor.getColumnIndexOrThrow("unit")),
                            cursor.getString(cursor.getColumnIndexOrThrow("description"))
                    ));
                }
            } finally {
                cursor.close();
            }
        }

        if (adapter == null) {
            adapter = new FoodItemAdapter(foodItems);
            foodItemsRecyclerView.setAdapter(adapter);
        } else {
            adapter.updateFoodItems(foodItems);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "ExpirationChannel", "Expiration Channel",
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Channel for food expiration notifications");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void scheduleCheckExpiringItemsWorker(Context context) {
        PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(
                CheckExpiringItemsWorker.class,
                24, TimeUnit.HOURS
        ).build();

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "CheckExpiringItemsWorker",
                ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
                workRequest
        );
    }
}
