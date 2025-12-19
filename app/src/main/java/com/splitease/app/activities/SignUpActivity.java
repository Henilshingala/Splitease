package com.splitease.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.splitease.app.R;
import com.splitease.app.databinding.ActivitySignUpBinding;
import com.splitease.app.utils.ValidationUtils;
import com.splitease.app.utils.DebugAuthUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * SignUpActivity handles user registration with email, username, mobile, and password
 * Simple registration without OTP verification
 */
public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        setupClickListeners();
    }

    private void setupClickListeners() {
        binding.btnSignUp.setOnClickListener(v -> {
            if (validateInputs()) {
                performSignUp();
            }
        });

        binding.tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
        
        // Debug: Long press on title to test Firebase connection
        binding.tvTitle.setOnLongClickListener(v -> {
            DebugAuthUtils.testFirebaseConnection(this);
            return true;
        });
        
        // Clear errors when user starts typing
        binding.etEmail.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilEmail.setError(null);
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        binding.etUsername.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilUsername.setError(null);
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        binding.etMobile.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilMobile.setError(null);
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        binding.etPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilPassword.setError(null);
            }
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private boolean validateInputs() {
        String email = binding.etEmail.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();
        String mobile = binding.etMobile.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Reset errors
        binding.tilEmail.setError(null);
        binding.tilUsername.setError(null);
        binding.tilMobile.setError(null);
        binding.tilPassword.setError(null);

        boolean isValid = true;

        // Validate email
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError(getString(R.string.field_required));
            isValid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            binding.tilEmail.setError(getString(R.string.invalid_email));
            isValid = false;
        }

        // Validate username
        if (TextUtils.isEmpty(username)) {
            binding.tilUsername.setError(getString(R.string.field_required));
            isValid = false;
        } else if (username.length() < 3) {
            binding.tilUsername.setError("Username must be at least 3 characters");
            isValid = false;
        }

        // Validate mobile
        if (TextUtils.isEmpty(mobile)) {
            binding.tilMobile.setError(getString(R.string.field_required));
            isValid = false;
        } else if (!ValidationUtils.isValidMobile(mobile)) {
            binding.tilMobile.setError(getString(R.string.invalid_mobile));
            isValid = false;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError(getString(R.string.field_required));
            isValid = false;
        } else if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.password_too_short));
            isValid = false;
        }

        return isValid;
    }

    private void performSignUp() {
        String email = binding.etEmail.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();
        String mobile = binding.etMobile.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        android.util.Log.d("SignUpActivity", "Starting signup process for email: " + email + ", username: " + username);
        showLoading(true);

        // Create user with email and password (no OTP verification needed)
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Email registration successful
                        android.util.Log.d("SignUpActivity", "Firebase Auth successful for: " + email);
                        saveUserProfile(email, username, mobile);
                    } else {
                        showLoading(false);
                        android.util.Log.e("SignUpActivity", "Firebase Auth failed", task.getException());
                        String errorMessage = "Registration failed";
                        if (task.getException() != null) {
                            String error = task.getException().getMessage();
                            android.util.Log.e("SignUpActivity", "Error details: " + error);
                            if (error.contains("email address is already in use")) {
                                errorMessage = "This email is already registered. Please use a different email or try signing in.";
                                binding.tilEmail.setError("Email already exists");
                            } else if (error.contains("weak-password")) {
                                errorMessage = "Password is too weak. Please use a stronger password.";
                                binding.tilPassword.setError("Password too weak");
                            } else if (error.contains("invalid-email")) {
                                errorMessage = "Invalid email format";
                                binding.tilEmail.setError("Invalid email");
                            } else if (error.contains("network")) {
                                errorMessage = "Network error. Please check your internet connection.";
                            } else if (error.contains("API key")) {
                                errorMessage = "Firebase configuration error. Please check your setup.";
                            } else {
                                errorMessage = "Registration failed: " + error;
                            }
                        }
                        Toast.makeText(SignUpActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }


    private void saveUserProfile(String email, String username, String mobile) {
        if (mAuth.getCurrentUser() == null) {
            showLoading(false);
            Toast.makeText(this, "Authentication error. Please try again.", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String userId = mAuth.getCurrentUser().getUid();
        
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("username", username.toLowerCase()); // Store username in lowercase for easier searching
        user.put("displayName", username); // Keep original case for display
        user.put("mobile", mobile);
        user.put("uid", userId);
        user.put("createdAt", System.currentTimeMillis());
        user.put("isActive", true);
        user.put("phoneVerified", false); // No phone verification required

        // Save to Realtime Database with detailed logging
        android.util.Log.d("SignUpActivity", "Attempting to save user profile for: " + email + " with userId: " + userId);
        database.child("users").child(userId).setValue(user)
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("SignUpActivity", "User profile saved successfully for: " + email);
                    // Now save username mapping for search functionality
                    database.child("usernames").child(username.toLowerCase()).setValue(userId)
                            .addOnSuccessListener(aVoid2 -> {
                                android.util.Log.d("SignUpActivity", "Username mapping saved for: " + username);
                                showLoading(false);
                                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                navigateToMainActivity();
                            })
                            .addOnFailureListener(e2 -> {
                                android.util.Log.e("SignUpActivity", "Failed to save username mapping", e2);
                                // Still proceed even if username mapping fails
                                showLoading(false);
                                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                                navigateToMainActivity();
                            });
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("SignUpActivity", "Failed to save user profile", e);
                    // Still proceed to main activity even if profile save fails
                    showLoading(false);
                    Toast.makeText(this, "Registration completed (profile save failed)", Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                });
    }

    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnSignUp.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSignUp.setEnabled(true);
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
