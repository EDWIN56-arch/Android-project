package com.example.foodwastereductionapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private TextView profileNameTextView;
    private TextView profileEmailTextView;
    private TextView firstNameTextView;
    private TextView secondNameTextView;
    private TextView lastNameTextView;
    private TextView phoneTextView;
    private TextView dobTextView;
    private TextView genderTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize TextViews
        profileNameTextView = findViewById(R.id.profile_name);
        profileEmailTextView = findViewById(R.id.profile_email); // Email TextView
        firstNameTextView = findViewById(R.id.first_name_text_view);
        secondNameTextView = findViewById(R.id.second_name_text_view);
        lastNameTextView = findViewById(R.id.last_name_text_view);
        phoneTextView = findViewById(R.id.phone_text_view);
        dobTextView = findViewById(R.id.dob_text_view);
        genderTextView = findViewById(R.id.gender_text_view);

        // Get the data passed from the previous activity
        Intent intent = getIntent();
        String firstName = intent.getStringExtra("FIRST_NAME");
        String secondName = intent.getStringExtra("SECOND_NAME");
        String lastName = intent.getStringExtra("LAST_NAME");
        String email = intent.getStringExtra("EMAIL");
        String phone = intent.getStringExtra("PHONE");
        String dob = intent.getStringExtra("DOB");
        String gender = intent.getStringExtra("GENDER");

        // Set the data to the TextViews
        if (firstName != null && secondName != null) {
            profileNameTextView.setText(firstName + " " + secondName); // Set combined name
        }

        // Display email or fallback if it's null/empty
        if (email != null && !email.isEmpty()) {
            profileEmailTextView.setText("Email: " + email); // Set email dynamically
        } else {
            profileEmailTextView.setText("Email not available"); // Fallback text
        }

        // Set individual fields
        if (firstName != null) {
            firstNameTextView.setText("First Name: " + firstName);
        }
        if (secondName != null) {
            secondNameTextView.setText("Second Name: " + secondName);
        }
        if (lastName != null) {
            lastNameTextView.setText("Last Name: " + lastName);
        }

        // Add country code to the phone number after sanitizing it
        if (phone != null) {
            // Sanitize the phone number by removing any extra "+" or leading zeroes
            phone = phone.replaceAll("[^0-9]", ""); // Remove non-numeric characters

            // Handle invalid prefixes like "10"
            if (phone.startsWith("10")) {
                phone = phone.substring(2); // Remove the "10" prefix
            }

            if (phone.startsWith("0")) {
                phone = phone.substring(1); // Remove leading zero
            }

            String countryCode = "+254";
            String fullPhoneNumber = countryCode + phone; // Concatenate sanitized phone number with country code
            phoneTextView.setText("Phone: " + fullPhoneNumber);
        } else {
            phoneTextView.setText("Phone: Not available");
        }

        if (dob != null) {
            dobTextView.setText("Date of Birth: " + dob);
        } else {
            dobTextView.setText("Date of Birth: Not available");
        }

        if (gender != null) {
            genderTextView.setText("Gender: " + gender);
        } else {
            genderTextView.setText("Gender: Not available");
        }
    }
}
