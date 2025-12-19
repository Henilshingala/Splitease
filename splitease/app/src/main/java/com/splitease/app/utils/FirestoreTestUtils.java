package com.splitease.app.utils;

import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Utility class for testing Realtime Database operations
 */
public class FirestoreTestUtils {
    
    private static final String TAG = "RealtimeDBTestUtils";
    private static DatabaseReference database = FirebaseDatabase.getInstance().getReference();
    
    /**
     * Test method to check if users are being saved to Realtime Database
     */
    public static void testFirestoreConnection() {
        Log.d(TAG, "Testing Realtime Database connection...");
        
        database.child("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        Log.d(TAG, "Realtime Database connection successful!");
                        Log.d(TAG, "Total users in database: " + dataSnapshot.getChildrenCount());
                        
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            Log.d(TAG, "User ID: " + userSnapshot.getKey());
                            Log.d(TAG, "User data: " + userSnapshot.getValue().toString());
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Realtime Database connection failed", databaseError.toException());
                    }
                });
    }
    
    /**
     * Test method to search for a specific user
     */
    public static void testUserSearch(String username) {
        Log.d(TAG, "Searching for user: " + username);
        
        UserSearchUtils.searchUsersByUsername(username, new UserSearchUtils.UserSearchCallback() {
            @Override
            public void onUsersFound(java.util.List<com.splitease.app.models.User> users) {
                Log.d(TAG, "Search completed. Found " + users.size() + " users");
                for (com.splitease.app.models.User user : users) {
                    Log.d(TAG, "Found user: " + user.getUsername() + " (" + user.getEmail() + ")");
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Search failed: " + error);
            }
        });
    }
}
