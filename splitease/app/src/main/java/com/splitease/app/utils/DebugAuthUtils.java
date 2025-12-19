package com.splitease.app.utils;

import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

/**
 * Debug utility for testing authentication
 */
public class DebugAuthUtils {
    
    private static final String TAG = "DebugAuthUtils";
    
    public static void testFirebaseConnection(AppCompatActivity activity) {
        Log.d(TAG, "Testing Firebase connection...");
        
        FirebaseAuth auth = FirebaseAuth.getInstance();
        DatabaseReference database = FirebaseDatabase.getInstance().getReference();
        
        // Test database write
        Map<String, Object> testData = new HashMap<>();
        testData.put("test", "connection");
        testData.put("timestamp", System.currentTimeMillis());
        
        database.child("test").setValue(testData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Firebase Database connection successful!");
                    Toast.makeText(activity, "Firebase Database: Connected ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Firebase Database connection failed", e);
                    Toast.makeText(activity, "Firebase Database: Failed ❌", Toast.LENGTH_SHORT).show();
                });
        
        // Test auth
        if (auth.getCurrentUser() != null) {
            Log.d(TAG, "✅ User already logged in: " + auth.getCurrentUser().getEmail());
            Toast.makeText(activity, "User logged in: " + auth.getCurrentUser().getEmail(), Toast.LENGTH_SHORT).show();
        } else {
            Log.d(TAG, "ℹ️ No user currently logged in");
            Toast.makeText(activity, "No user logged in", Toast.LENGTH_SHORT).show();
        }
    }
    
    public static void simpleSignup(AppCompatActivity activity, String email, String password) {
        Log.d(TAG, "Starting simple signup for: " + email);
        
        FirebaseAuth auth = FirebaseAuth.getInstance();
        
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    Log.d(TAG, "✅ Simple signup successful!");
                    Toast.makeText(activity, "Signup successful! ✅", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Simple signup failed", e);
                    Toast.makeText(activity, "Signup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
