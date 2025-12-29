package com.example.foodwastereductionapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class ToExpireActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FoodItemAdapterToexpire foodItemAdapter;
    private List<FoodItemToexpire> foodItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_to_expire);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Set toolbar title
        getSupportActionBar().setTitle("List of Items Expiring in 4 Days to Come.");

        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recyclerViewToExpire);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize food item list
        foodItemList = new ArrayList<>();

        // Load food items from the database
        loadFoodItems();

        // Handle empty state
        if (foodItemList.isEmpty()) {
            Log.d("Adapter", "No expiring items found."); // Debugging log
            findViewById(R.id.emptyTextView).setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            // Sort the items by expiration date (nearest expiration first)
            sortFoodItems();

            // Set adapter with data
            foodItemAdapter = new FoodItemAdapterToexpire(foodItemList);
            recyclerView.setAdapter(foodItemAdapter);
            Log.d("Adapter", "Expiring items found: " + foodItemList.size());
        }
    }

    private void loadFoodItems() {
        // Access the database and query items expiring within 4 days
        FoodWasteDatabaseHelper dbHelper = new FoodWasteDatabaseHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String expirationThreshold = getExpirationThreshold();
        Cursor cursor = db.rawQuery("SELECT * FROM " + FoodWasteDatabaseHelper.TABLE_ITEMS +
                " WHERE " + FoodWasteDatabaseHelper.COLUMN_EXPIRATION_DATE + " <= ?", new String[]{expirationThreshold});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Get column indices
                int nameIndex = cursor.getColumnIndex(FoodWasteDatabaseHelper.COLUMN_NAME);
                int expirationDateIndex = cursor.getColumnIndex(FoodWasteDatabaseHelper.COLUMN_EXPIRATION_DATE);

                // Check column indices and retrieve data
                if (nameIndex != -1 && expirationDateIndex != -1) {
                    String name = cursor.getString(nameIndex);
                    String expirationDate = cursor.getString(expirationDateIndex);

                    // Check if the item expires within 4 days
                    if (isExpiringSoon(expirationDate)) {
                        foodItemList.add(new FoodItemToexpire(name, expirationDate));
                    }
                }
            } while (cursor.moveToNext());

            cursor.close();
        }
    }

    private String getExpirationThreshold() {
        // Calculate the current date + 4 days
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, 4);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    private boolean isExpiringSoon(String expirationDate) {
        // Compare expiration date with the threshold (current date + 4 days)
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
            Calendar thresholdCalendar = Calendar.getInstance();
            thresholdCalendar.add(Calendar.DAY_OF_YEAR, 4);

            Calendar expirationCalendar = Calendar.getInstance();
            expirationCalendar.setTime(sdf.parse(expirationDate));

            // Check if expiration date is within 4 days
            return expirationCalendar.before(thresholdCalendar) || expirationCalendar.equals(thresholdCalendar);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sort food items by expiration date (nearest first)
    private void sortFoodItems() {
        foodItemList.sort(new Comparator<FoodItemToexpire>() {
            @Override
            public int compare(FoodItemToexpire item1, FoodItemToexpire item2) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
                try {
                    Calendar cal1 = Calendar.getInstance();
                    cal1.setTime(sdf.parse(item1.getExpirationDate()));

                    Calendar cal2 = Calendar.getInstance();
                    cal2.setTime(sdf.parse(item2.getExpirationDate()));

                    return cal1.compareTo(cal2);
                } catch (Exception e) {
                    e.printStackTrace();
                    return 0;
                }
            }
        });
    }
}
