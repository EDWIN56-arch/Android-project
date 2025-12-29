package com.example.foodwastereductionapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText emailInput, newPasswordInput;
    private Button resetPasswordButton;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        // Initialize views
        emailInput = findViewById(R.id.email_input);
        newPasswordInput = findViewById(R.id.new_password_input);
        resetPasswordButton = findViewById(R.id.reset_password_button);

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Set up click listener for reset password button
        resetPasswordButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String newPassword = newPasswordInput.getText().toString().trim();

            // Validate input
            if (email.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Check if email exists and update password
                if (dbHelper.updatePassword(email, newPassword)) {
                    Toast.makeText(this, "Password reset successfully!", Toast.LENGTH_SHORT).show();
                    finish(); // Close activity after success
                } else {
                    Toast.makeText(this, "Error: Email not found", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
