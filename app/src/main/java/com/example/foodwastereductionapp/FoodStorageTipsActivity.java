package com.example.foodwastereductionapp;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Locale;

public class FoodStorageTipsActivity extends AppCompatActivity {

    private EditText foodInput;
    private Button searchButton;
    private TextView tipsText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_storage_tips);

        // Initialize UI elements
        foodInput = findViewById(R.id.foodInput);
        searchButton = findViewById(R.id.searchButton);
        tipsText = findViewById(R.id.tipsText);
        progressBar = findViewById(R.id.progressBar);

        searchButton.setOnClickListener(v -> {
            String foodName = foodInput.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (!foodName.isEmpty()) {
                fetchFoodStorageTips(foodName);
            } else {
                tipsText.setText("Please enter a food item.");
            }
        });
    }

    private void fetchFoodStorageTips(String foodName) {
        progressBar.setVisibility(View.VISIBLE);
        tipsText.setText("");

        new Thread(() -> {
            try {
                // Read the JSON file from the assets folder
                InputStreamReader isr = new InputStreamReader(getAssets().open("food_storage_tips.json"));
                BufferedReader reader = new BufferedReader(isr);
                StringBuilder jsonBuilder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    jsonBuilder.append(line);
                }

                reader.close();
                isr.close();

                JSONObject jsonObject = new JSONObject(jsonBuilder.toString());
                JSONArray foodItems = jsonObject.getJSONArray("foodItems");

                boolean found = false;
                for (int i = 0; i < foodItems.length(); i++) {
                    JSONObject foodObject = foodItems.getJSONObject(i);
                    if (foodObject.getString("name").toLowerCase(Locale.ROOT).equals(foodName)) {
                        found = true;

                        // Get the description and tips
                        String description = foodObject.getString("description");
                        JSONArray tipsArray = foodObject.getJSONArray("tips");
                        StringBuilder tipsBuilder = new StringBuilder();

                        for (int j = 0; j < tipsArray.length(); j++) {
                            tipsBuilder.append("- ").append(tipsArray.getString(j)).append("\n");
                        }

                        String result = "Food: " + foodObject.getString("name") + "\n\nDescription: " + description + "\n\nStorage Tips:\n" + tipsBuilder;
                        runOnUiThread(() -> updateUI(result));
                        break;
                    }
                }

                if (!found) {
                    runOnUiThread(() -> updateUI("Food item not found. Please try another."));
                }

            } catch (Exception e) {
                Log.e("JSON Error", "Error reading JSON", e);
                runOnUiThread(() -> updateUI("Error fetching data. Please try again."));
            }
        }).start();
    }

    private void updateUI(String message) {
        progressBar.setVisibility(View.GONE);
        tipsText.setText(message);
    }
}
