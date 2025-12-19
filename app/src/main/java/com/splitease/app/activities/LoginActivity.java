package com.splitease.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.R;
import com.splitease.app.databinding.ActivityLoginBinding;
import com.splitease.app.utils.ValidationUtils;
import com.splitease.app.utils.DebugAuthUtils;

/**
 * LoginActivity handles user authentication using email/mobile and password
 * Supports login with both email address and mobile number
 */
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // Always show login screen (no auto-login)
        android.util.Log.d("LoginActivity", "Login screen displayed");

        setupClickListeners();
    }

    private void setupClickListeners() {
        // Login button click
        binding.btnLogin.setOnClickListener(v -> {
            if (validateInputs()) {
                performLogin();
            }
        });

        binding.tvSignUpLink.setOnClickListener(v -> {
            startActivity(new Intent(this, SignUpActivity.class));
        });
        
        binding.tvAppTitle.setOnLongClickListener(v -> {
            DebugAuthUtils.testFirebaseConnection(this);
            return true;
        });
    }

    private boolean validateInputs() {
        String emailOrMobile = binding.etEmailMobile.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Reset errors
        binding.tilEmailMobile.setError(null);
        binding.tilPassword.setError(null);

        boolean isValid = true;

        if (TextUtils.isEmpty(emailOrMobile)) {
            binding.tilEmailMobile.setError(getString(R.string.field_required));
            isValid = false;
        } else if (!ValidationUtils.isValidEmail(emailOrMobile) && !ValidationUtils.isValidMobile(emailOrMobile)) {
            binding.tilEmailMobile.setError("Please enter a valid email or mobile number");
            isValid = false;
        }

        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError(getString(R.string.field_required));
            isValid = false;
        } else if (password.length() < 6) {
            binding.tilPassword.setError(getString(R.string.password_too_short));
            isValid = false;
        }

        return isValid;
    }

    private void performLogin() {
        String emailOrMobile = binding.etEmailMobile.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        android.util.Log.d("LoginActivity", "Starting login for: " + emailOrMobile);
        showLoading(true);

        // Check if input is email or mobile
        if (Patterns.EMAIL_ADDRESS.matcher(emailOrMobile).matches()) {
            // Input is email, login directly
            android.util.Log.d("LoginActivity", "Input detected as email, logging in directly");
            loginWithEmail(emailOrMobile, password);
        } else if (ValidationUtils.isValidMobile(emailOrMobile)) {
            // Input is mobile number, find associated email
            android.util.Log.d("LoginActivity", "Input detected as mobile, finding associated email");
            findUserByMobile(emailOrMobile, password);
        } else {
            // Invalid format, show error
            showLoading(false);
            binding.tilEmailMobile.setError("Please enter a valid email or mobile number");
        }
    }

    private void loginWithEmail(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        // Login successful
                        android.util.Log.d("LoginActivity", "Login successful for: " + email);
                        navigateToMainActivity();
                    } else {
                        // Login failed
                        android.util.Log.e("LoginActivity", "Login failed for: " + email, task.getException());
                        String errorMessage = "Authentication failed";
                        if (task.getException() != null) {
                            String error = task.getException().getMessage();
                            android.util.Log.e("LoginActivity", "Detailed error: " + error);
                            if (error.contains("password is invalid") || error.contains("wrong-password")) {
                                errorMessage = "Wrong password. Please check your password and try again.";
                            } else if (error.contains("user-not-found") || error.contains("no user record")) {
                                errorMessage = "No account found with this email. Please sign up first.";
                            } else if (error.contains("invalid-email")) {
                                errorMessage = "Invalid email format.";
                            } else if (error.contains("too-many-requests")) {
                                errorMessage = "Too many failed attempts. Please try again later.";
                            } else if (error.contains("network")) {
                                errorMessage = "Network error. Please check your internet connection.";
                            } else {
                                errorMessage = "Login failed: " + error;
                            }
                        }
                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void findUserByMobile(String mobile, String password) {
        // Query Realtime Database to find user by mobile number
        database.child("users")
                .orderByChild("mobile")
                .equalTo(mobile)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            // User found, get email and login
                            for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                                String email = userSnapshot.child("email").getValue(String.class);
                                if (email != null) {
                                    loginWithEmail(email, password);
                                    return;
                                }
                            }
                            showLoading(false);
                            Toast.makeText(LoginActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                        } else {
                            showLoading(false);
                            Toast.makeText(LoginActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        showLoading(false);
                        Toast.makeText(LoginActivity.this, "Error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnLogin.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnLogin.setEnabled(true);
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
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
