package com.example.foodwastereductionapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BasicProfileActivity extends AppCompatActivity {
    private TextView nameTextView, emailTextView, phoneTextView;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basic_profile);

        // Find views
        nameTextView = findViewById(R.id.textViewName);
        emailTextView = findViewById(R.id.textViewEmail);
        phoneTextView = findViewById(R.id.textViewPhone);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("UserProfile", MODE_PRIVATE);

        // Load updated data from SharedPreferences
        String firstName = sharedPreferences.getString("first_name", "N/A");
        String secondName = sharedPreferences.getString("second_name", "");
        String lastName = sharedPreferences.getString("last_name", "");
        String name = firstName + " " + secondName + " " + lastName; // Combining full name

        String email = sharedPreferences.getString("email", "N/A");
        String phone = sharedPreferences.getString("phone", "N/A");

        // Display the updated data
        nameTextView.setText(name);
        emailTextView.setText(email);
        phoneTextView.setText(phone);
    }
}
