package com.splitease.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.splitease.app.R;
import com.splitease.app.databinding.ActivityOtpVerificationBinding;

import java.util.HashMap;
import java.util.Map;

/**
 * OtpVerificationActivity - Currently unused as app uses email/password authentication
 * This activity is kept for potential future phone verification features
 * @deprecated Not currently used in the authentication flow
 */
@Deprecated
public class OtpVerificationActivity extends AppCompatActivity {

    private ActivityOtpVerificationBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    
    private String verificationId;
    private String phoneNumber;
    private String email;
    private String username;
    private String mobile;
    
    private CountDownTimer countDownTimer;
    private EditText[] otpInputs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // Get data from intent
        getIntentData();
        
        // Initialize OTP inputs array
        initializeOtpInputs();
        
        // Setup UI
        setupUI();
        setupClickListeners();
        setupOtpInputs();
        
        // Start countdown timer
        startCountdownTimer();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        verificationId = intent.getStringExtra("verificationId");
        phoneNumber = intent.getStringExtra("phoneNumber");
        email = intent.getStringExtra("email");
        username = intent.getStringExtra("username");
        mobile = intent.getStringExtra("mobile");
    }

    private void initializeOtpInputs() {
        otpInputs = new EditText[]{
            binding.etOtp1, binding.etOtp2, binding.etOtp3,
            binding.etOtp4, binding.etOtp5, binding.etOtp6
        };
    }

    private void setupUI() {
        // Set phone number in message
        String message = getString(R.string.enter_otp_message, phoneNumber);
        binding.tvOtpMessage.setText(message);
    }

    private void setupClickListeners() {
        // Back button
        binding.btnBack.setOnClickListener(v -> finish());

        // Verify button
        binding.btnVerify.setOnClickListener(v -> {
            String otp = getEnteredOtp();
            if (otp.length() == 6) {
                verifyOtp(otp);
            } else {
                Toast.makeText(this, getString(R.string.invalid_otp), Toast.LENGTH_SHORT).show();
            }
        });

        // Resend code
        binding.tvResendCode.setOnClickListener(v -> {
            if (binding.tvResendCode.isEnabled()) {
                resendOtp();
            }
        });
    }

    private void setupOtpInputs() {
        for (int i = 0; i < otpInputs.length; i++) {
            final int index = i;
            otpInputs[i].addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() == 1) {
                        // Move to next input
                        if (index < otpInputs.length - 1) {
                            otpInputs[index + 1].requestFocus();
                        }
                    } else if (s.length() == 0) {
                        // Move to previous input
                        if (index > 0) {
                            otpInputs[index - 1].requestFocus();
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {
                    // Auto-verify when all digits are entered
                    if (getEnteredOtp().length() == 6) {
                        verifyOtp(getEnteredOtp());
                    }
                }
            });
        }
    }

    private String getEnteredOtp() {
        StringBuilder otp = new StringBuilder();
        for (EditText input : otpInputs) {
            otp.append(input.getText().toString().trim());
        }
        return otp.toString();
    }

    private void verifyOtp(String otp) {
        showLoading(true);
        
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, otp);
        
        mAuth.getCurrentUser().linkWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    showLoading(false);
                    if (task.isSuccessful()) {
                        // Phone verification successful
                        saveUserProfile();
                    } else {
                        Toast.makeText(this, 
                            "Verification failed: " + task.getException().getMessage(), 
                            Toast.LENGTH_SHORT).show();
                        clearOtpInputs();
                    }
                });
    }

    private void resendOtp() {
        // Implementation for resending OTP
        Toast.makeText(this, getString(R.string.otp_sent), Toast.LENGTH_SHORT).show();
        startCountdownTimer();
    }

    private void saveUserProfile() {
        String userId = mAuth.getCurrentUser().getUid();
        
        Map<String, Object> user = new HashMap<>();
        user.put("email", email);
        user.put("username", username);
        user.put("mobile", mobile);
        user.put("uid", userId);
        user.put("phoneVerified", true);
        user.put("createdAt", System.currentTimeMillis());

        database.child("users").child(userId)
                .setValue(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registration completed successfully!", Toast.LENGTH_SHORT).show();
                    navigateToMainActivity();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to save profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void startCountdownTimer() {
        binding.tvResendCode.setEnabled(false);
        binding.tvTimer.setVisibility(View.VISIBLE);
        
        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                binding.tvTimer.setText(getString(R.string.resend_in, (int) seconds));
            }

            @Override
            public void onFinish() {
                binding.tvResendCode.setEnabled(true);
                binding.tvTimer.setVisibility(View.GONE);
            }
        };
        countDownTimer.start();
    }

    private void clearOtpInputs() {
        for (EditText input : otpInputs) {
            input.setText("");
        }
        otpInputs[0].requestFocus();
    }

    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnVerify.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnVerify.setEnabled(true);
        }
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(OtpVerificationActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        binding = null;
    }
}
