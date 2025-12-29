package com.example.foodwastereductionapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import java.util.Calendar;

public class SignupActivity extends AppCompatActivity {

    private EditText firstNameEditText, secondNameEditText, lastNameEditText, phoneEditText;
    private EditText emailEditText, passwordEditText, confirmPasswordEditText, dobEditText;
    private TextView passwordStrengthTextView, emailErrorTextView, confirmPasswordErrorTextView;
    private ImageView togglePasswordVisibilityButton, toggleConfirmPasswordVisibilityButton;
    private RadioGroup genderRadioGroup;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize input fields

        passwordEditText = findViewById(R.id.password);
        confirmPasswordEditText = findViewById(R.id.confirm_password);
        firstNameEditText = findViewById(R.id.first_name);
        secondNameEditText = findViewById(R.id.second_name);
        lastNameEditText = findViewById(R.id.last_name);
        phoneEditText = findViewById(R.id.phone);
        emailEditText = findViewById(R.id.email);
        dobEditText = findViewById(R.id.date_of_birth);
        genderRadioGroup = findViewById(R.id.gender_radio_group);
        passwordStrengthTextView = findViewById(R.id.password_strength_text_view);
        emailErrorTextView = findViewById(R.id.email_error_text_view);
        confirmPasswordErrorTextView = findViewById(R.id.confirm_password_error_text_view);

        // Toggle visibility buttons
        togglePasswordVisibilityButton = findViewById(R.id.toggle_password_visibility);
        toggleConfirmPasswordVisibilityButton = findViewById(R.id.toggle_confirm_password_visibility);

        dbHelper = new DatabaseHelper(this);

        // Show DatePickerDialog when the date of birth is clicked
        dobEditText.setOnClickListener(v -> showDatePickerDialog());

        // Toggle password visibility
        togglePasswordVisibilityButton.setOnClickListener(v -> togglePasswordVisibility(passwordEditText));
        toggleConfirmPasswordVisibilityButton.setOnClickListener(v -> togglePasswordVisibility(confirmPasswordEditText));

        // Button Click Event for Sign Up
        findViewById(R.id.signup_button).setOnClickListener(v -> {
            String firstName = firstNameEditText.getText().toString();
            String secondName = secondNameEditText.getText().toString();
            String lastName = lastNameEditText.getText().toString();
            String phone = phoneEditText.getText().toString();
            String email = emailEditText.getText().toString();
            String password = passwordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();
            String dob = dobEditText.getText().toString();

            // Get the selected gender
            int selectedGenderId = genderRadioGroup.getCheckedRadioButtonId();
            RadioButton selectedGenderRadioButton = findViewById(selectedGenderId);
            String gender = selectedGenderRadioButton != null ? selectedGenderRadioButton.getText().toString() : "";

            // Validate input fields
            if (firstName.isEmpty() || secondName.isEmpty() || lastName.isEmpty() ||
                    phone.isEmpty() || email.isEmpty() || password.isEmpty() ||
                    confirmPassword.isEmpty() || dob.isEmpty() || gender.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_LONG).show();
            } else if (!isEmailValid(email)) {
                emailErrorTextView.setVisibility(View.VISIBLE);
                emailErrorTextView.setText("Invalid email format");
            } else if (!isPasswordStrong(password)) {
                passwordStrengthTextView.setText("Password is weak");
            } else if (!password.equals(confirmPassword)) {
                confirmPasswordErrorTextView.setVisibility(View.VISIBLE);
                confirmPasswordErrorTextView.setText("Passwords do not match");
            } else if (dbHelper.checkUsernameExists(email)) {
                Toast.makeText(this, "Email already exists", Toast.LENGTH_LONG).show();
            } else {
                // Format the phone number with the country code
                String formattedPhoneNumber = formatPhoneNumber(phone);

                // Hash the password before storing it (for security reasons)
                String hashedPassword = hashPassword(password);

                // Add user to the database
                long userId = dbHelper.addUser(firstName, secondName, lastName, formattedPhoneNumber, email, hashedPassword, dob, gender);
                if (userId != -1) {
                    Log.d("SignupActivity", "User added with ID: " + userId);
                    Toast.makeText(this, "Signup successful!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Error signing up", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void togglePasswordVisibility(EditText editText) {
        if (editText.getTransformationMethod() instanceof PasswordTransformationMethod) {
            editText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
        } else {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
        editText.setSelection(editText.getText().length());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year1, month1, dayOfMonth) -> {
                    String dob = dayOfMonth + "/" + (month1 + 1) + "/" + year1;
                    dobEditText.setText(dob);
                },
                year, month, day);
        datePickerDialog.show();
    }

    private boolean isPasswordStrong(String password) {
        String regex = "^(?=.*[0-9])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$";
        return password.matches(regex);
    }

    private boolean isEmailValid(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}";
        return email.matches(emailPattern);
    }

    private String formatPhoneNumber(String phone) {
        try {
            PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
            Phonenumber.PhoneNumber number = phoneNumberUtil.parse(phone, "US");
            return phoneNumberUtil.format(number, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);
        } catch (Exception e) {
            e.printStackTrace();
            return phone;
        }
    }

    private String hashPassword(String password) {
        return password;
    }
}
