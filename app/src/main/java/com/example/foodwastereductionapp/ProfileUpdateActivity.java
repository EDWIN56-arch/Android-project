package com.example.foodwastereductionapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class ProfileUpdateActivity extends AppCompatActivity {

    private EditText etFirstName, etSecondName, etLastName, etEmail, etPhone, etDob, etGender;
    private DatabaseHelper databaseHelper; // Your database helper class

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_update);

        // Initialize UI elements
        etFirstName = findViewById(R.id.et_first_name);
        etSecondName = findViewById(R.id.et_second_name);
        etLastName = findViewById(R.id.et_last_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etDob = findViewById(R.id.et_dob);
        etGender = findViewById(R.id.et_gender);

        // Initialize DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Set click listener for Date of Birth field
        etDob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get the current date
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                // Create a DatePickerDialog
                DatePickerDialog datePickerDialog = new DatePickerDialog(
                        ProfileUpdateActivity.this,
                        new DatePickerDialog.OnDateSetListener() {
                            @Override
                            public void onDateSet(DatePicker view, int selectedYear, int selectedMonth, int selectedDay) {
                                // Format the selected date as yyyy/MM/dd
                                String formattedDate = selectedYear + "/" + (selectedMonth + 1) + "/" + selectedDay;
                                etDob.setText(formattedDate);
                            }
                        },
                        year, month, day
                );

                // Show the dialog
                datePickerDialog.show();
            }
        });

        // Set click listener for Save button
        findViewById(R.id.btn_save_profile).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveProfileData();
            }
        });
    }

    private void saveProfileData() {
        // Get values from the EditText fields
        String firstName = etFirstName.getText().toString().trim();
        String secondName = etSecondName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String gender = etGender.getText().toString().trim();

        // Ensure the required fields are filled
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Call the updateUserProfile method from the database helper to update the user data
        boolean isUpdated = databaseHelper.updateUserProfile(email, firstName, secondName, lastName, phone, dob, gender);

        // Show success or error message
        if (isUpdated) {
            Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();
            // Optionally reload the updated data (for example, call loadProfileData)
        } else {
            Toast.makeText(this, "Error updating profile. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
