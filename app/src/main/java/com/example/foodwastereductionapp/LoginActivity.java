package com.example.foodwastereductionapp;

import android.animation.Animator;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameEditText, passwordEditText;
    private Button loginButton, signupButton;
    private ImageView togglePasswordVisibilityButton;
    private ImageView appLogo;
    private TextView forgotPasswordTextView;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize views
        appLogo = findViewById(R.id.app_logo);
        usernameEditText = findViewById(R.id.username);
        passwordEditText = findViewById(R.id.password);
        loginButton = findViewById(R.id.login_button);
        signupButton = findViewById(R.id.signup_button);
        togglePasswordVisibilityButton = findViewById(R.id.toggle_password_visibility);
        forgotPasswordTextView = findViewById(R.id.forgot_password);

        // Initialize database helper and session manager
        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Start logo side-rotation animation
        startSideRotationAnimation();

        // Toggle password visibility
        togglePasswordVisibilityButton.setOnClickListener(v -> togglePasswordVisibility());

        // Set up click listener for login button
        loginButton.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            // Validate input
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
            } else {
                // Check credentials in the database
                if (dbHelper.checkUserCredentials(username, password)) {
                    Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // Call sessionManager login method
                    sessionManager.login();

                    // Retrieve user details from the database
                    UserActivity user = dbHelper.getUserByEmail(username);

                    if (user != null) {
                        // Redirect to HomePageActivity after successful login
                        Intent intent = new Intent(LoginActivity.this, HomePageActivity.class);
                        intent.putExtra("FIRST_NAME", user.getFirstName());
                        intent.putExtra("SECOND_NAME", user.getSecondName());
                        intent.putExtra("LAST_NAME", user.getLastName());
                        intent.putExtra("PHONE", user.getPhone());
                        intent.putExtra("EMAIL", user.getEmail());
                        intent.putExtra("DOB", user.getDateOfBirth());
                        intent.putExtra("GENDER", user.getGender());
                        startActivity(intent);
                        finish(); // Close LoginActivity
                    } else {
                        Toast.makeText(this, "Error fetching user details", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Invalid credentials. Please check your email and password.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Set up click listener for signup button
        signupButton.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
            startActivity(intent);
        });

        // Navigate to ResetPasswordActivity on forgot password click
        forgotPasswordTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ResetPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void togglePasswordVisibility() {
        if (passwordEditText.getTransformationMethod() instanceof PasswordTransformationMethod) {
            // Show password
            passwordEditText.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            togglePasswordVisibilityButton.setImageResource(R.drawable.ic_visibility); // Set visible icon
        } else {
            // Hide password
            passwordEditText.setTransformationMethod(PasswordTransformationMethod.getInstance());
            togglePasswordVisibilityButton.setImageResource(R.drawable.ic_visibility_off); // Set invisible icon
        }
        passwordEditText.setSelection(passwordEditText.getText().length()); // Move cursor to end
    }

    private void startSideRotationAnimation() {
        ObjectAnimator sideRotation = ObjectAnimator.ofFloat(appLogo, "rotationY", 0f, 360f);
        sideRotation.setDuration(5000); // Duration for one complete rotation (5 seconds)
        sideRotation.setRepeatCount(0); // Do not repeat automatically

        sideRotation.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                // No action needed
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                // Use Handler with Looper to avoid the deprecation warning
                new Handler(Looper.getMainLooper()).postDelayed(sideRotation::start, 2000); // 2 seconds delay
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                // No action needed
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
                // No action needed
            }
        });

        sideRotation.start();
    }
}