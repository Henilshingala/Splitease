package com.splitease.app.utils;

import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for searching users in Realtime Database
 */
public class UserSearchUtils {
    
    private static final String TAG = "UserSearchUtils";
    private static DatabaseReference database = FirebaseDatabase.getInstance().getReference();
    
    public interface UserSearchCallback {
        void onUsersFound(List<User> users);
        void onError(String error);
    }
    
    /**
     * Search users by username
     * @param query The search query (username)
     * @param callback Callback to handle results
     */
    public static void searchUsersByUsername(String query, UserSearchCallback callback) {
        if (query == null || query.trim().isEmpty()) {
            callback.onUsersFound(new ArrayList<>());
            return;
        }
        
        String searchQuery = query.toLowerCase().trim();
        Log.d(TAG, "Searching for users with query: " + searchQuery);
        
        // First try to get all users and filter locally (simpler approach)
        database.child("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<User> users = new ArrayList<>();
                        Log.d(TAG, "Total users in database: " + dataSnapshot.getChildrenCount());
                        
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            try {
                                User user = userSnapshot.getValue(User.class);
                                if (user != null) {
                                    Log.d(TAG, "Checking user: " + user.getUsername() + " (active: " + user.isActive() + ")");
                                    // Check if username contains the search query
                                    if (user.getUsername() != null && 
                                        user.getUsername().toLowerCase().contains(searchQuery) &&
                                        user.isActive()) {
                                        users.add(user);
                                        Log.d(TAG, "Added user to results: " + user.getUsername());
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing user data: " + userSnapshot.getKey(), e);
                            }
                        }
                        Log.d(TAG, "Found " + users.size() + " users for query: " + query);
                        callback.onUsersFound(users);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error searching users", databaseError.toException());
                        callback.onError("Failed to search users: " + databaseError.getMessage());
                    }
                });
    }
    
    /**
     * Search users by email
     * @param email The email to search for
     * @param callback Callback to handle results
     */
    public static void searchUserByEmail(String email, UserSearchCallback callback) {
        if (email == null || email.trim().isEmpty()) {
            callback.onUsersFound(new ArrayList<>());
            return;
        }
        
        database.child("users")
                .orderByChild("email")
                .equalTo(email.toLowerCase().trim())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<User> users = new ArrayList<>();
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            try {
                                User user = userSnapshot.getValue(User.class);
                                if (user != null && user.isActive()) {
                                    users.add(user);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing user data: " + userSnapshot.getKey(), e);
                            }
                        }
                        callback.onUsersFound(users);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error searching user by email", databaseError.toException());
                        callback.onError("Failed to search user: " + databaseError.getMessage());
                    }
                });
    }
    
    /**
     * Get all users (for testing purposes)
     * @param callback Callback to handle results
     */
    public static void getAllUsers(UserSearchCallback callback) {
        database.child("users")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        List<User> users = new ArrayList<>();
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            try {
                                User user = userSnapshot.getValue(User.class);
                                if (user != null && user.isActive()) {
                                    users.add(user);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing user data: " + userSnapshot.getKey(), e);
                            }
                        }
                        Log.d(TAG, "Retrieved " + users.size() + " total users");
                        callback.onUsersFound(users);
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        Log.e(TAG, "Error getting all users", databaseError.toException());
                        callback.onError("Failed to get users: " + databaseError.getMessage());
                    }
                });
    }
}
