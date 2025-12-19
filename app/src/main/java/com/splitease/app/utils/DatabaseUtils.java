package com.splitease.app.utils;

import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Centralized utility class for common database operations
 * Eliminates code duplication and provides consistent database access
 */
public class DatabaseUtils {
    
    private static final String TAG = "DatabaseUtils";
    private static DatabaseReference database = FirebaseDatabase.getInstance().getReference();
    
    /**
     * Helper method to encode email for Firebase key compatibility
     * Centralizes this logic to avoid duplication across activities
     */
    public static String encodeEmailForFirebase(String email) {
        if (email == null || email.isEmpty()) {
            Log.w(TAG, "Attempting to encode null or empty email");
            return "";
        }
        return email.replace(".", "_").replace("@", "_at_");
    }
    
    /**
     * Get the current user's encoded email for database operations
     * Returns null if user is not authenticated
     */
    public static String getCurrentUserEncodedEmail() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null || currentUser.getEmail() == null) {
            Log.w(TAG, "No authenticated user or email found");
            return null;
        }
        return encodeEmailForFirebase(currentUser.getEmail());
    }
    
    /**
     * Get database reference for user-specific groups
     */
    public static DatabaseReference getUserGroupsRef(String encodedEmail) {
        if (encodedEmail == null || encodedEmail.isEmpty()) {
            Log.e(TAG, "Cannot create groups reference with null/empty encoded email");
            return null;
        }
        return database.child("users").child(encodedEmail).child("groups");
    }
    
    /**
     * Get database reference for specific group members
     */
    public static DatabaseReference getGroupMembersRef(String encodedEmail, String groupId) {
        if (encodedEmail == null || encodedEmail.isEmpty() || groupId == null || groupId.isEmpty()) {
            Log.e(TAG, "Cannot create members reference with null/empty parameters");
            return null;
        }
        return database.child("users").child(encodedEmail).child("groups").child(groupId).child("members");
    }
    
    /**
     * Get database reference for specific group expenses
     */
    public static DatabaseReference getGroupExpensesRef(String encodedEmail, String groupId) {
        if (encodedEmail == null || encodedEmail.isEmpty() || groupId == null || groupId.isEmpty()) {
            Log.e(TAG, "Cannot create expenses reference with null/empty parameters");
            return null;
        }
        return database.child("users").child(encodedEmail).child("groups").child(groupId).child("expenses");
    }
    
    /**
     * Validate user authentication
     * Returns true if user is properly authenticated
     */
    public static boolean isUserAuthenticated() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        boolean isAuthenticated = currentUser != null && currentUser.getEmail() != null;
        
        if (!isAuthenticated) {
            Log.w(TAG, "User authentication check failed");
        }
        
        return isAuthenticated;
    }
    
    /**
     * Get current user ID safely
     */
    public static String getCurrentUserId() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Log.w(TAG, "No current user found");
            return null;
        }
        return currentUser.getUid();
    }
    
    /**
     * Get current user email safely
     */
    public static String getCurrentUserEmail() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Log.w(TAG, "No current user found");
            return null;
        }
        return currentUser.getEmail();
    }
    
    /**
     * Validate group ID format for security
     */
    public static boolean isValidGroupId(String groupId) {
        if (groupId == null || groupId.trim().isEmpty()) {
            Log.w(TAG, "Group ID is null or empty");
            return false;
        }
        
        // Group ID should be alphanumeric with hyphens (Firebase push key format)
        String trimmedId = groupId.trim();
        if (trimmedId.length() < 10 || trimmedId.length() > 30) {
            Log.w(TAG, "Group ID length is invalid: " + trimmedId.length());
            return false;
        }
        
        if (!trimmedId.matches("^[a-zA-Z0-9_-]+$")) {
            Log.w(TAG, "Group ID contains invalid characters");
            return false;
        }
        
        return true;
    }
    
    /**
     * Validate member ID format for security
     */
    public static boolean isValidMemberId(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            Log.w(TAG, "Member ID is null or empty");
            return false;
        }
        
        String trimmedId = memberId.trim();
        if (trimmedId.length() < 10 || trimmedId.length() > 50) {
            Log.w(TAG, "Member ID length is invalid: " + trimmedId.length());
            return false;
        }
        
        if (!trimmedId.matches("^[a-zA-Z0-9_-]+$")) {
            Log.w(TAG, "Member ID contains invalid characters");
            return false;
        }
        
        return true;
    }
    
    /**
     * Sanitize user input to prevent injection attacks
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        
        // Remove potentially dangerous characters and trim
        return input.trim()
                   .replaceAll("[<>\"'&]", "")  // Remove HTML/XML dangerous chars
                   .replaceAll("\\s+", " ");    // Normalize whitespace
    }
}
