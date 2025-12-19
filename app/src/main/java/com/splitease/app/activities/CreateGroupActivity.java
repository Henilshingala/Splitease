package com.splitease.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.splitease.app.R;
import com.splitease.app.databinding.ActivityCreateGroupBinding;
import com.splitease.app.models.Group;
import com.splitease.app.utils.DatabaseUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * CreateGroupActivity - Allows users to create new groups
 */
public class CreateGroupActivity extends AppCompatActivity {

    private ActivityCreateGroupBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.d("CreateGroupActivity", "onCreate called");
        
        try {
            binding = ActivityCreateGroupBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            android.util.Log.d("CreateGroupActivity", "Layout inflated successfully");

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            database = FirebaseDatabase.getInstance().getReference();

            // Check if user is authenticated
            if (mAuth.getCurrentUser() == null) {
                android.util.Log.e("CreateGroupActivity", "User not authenticated");
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            setupToolbar();
            setupClickListeners();
            android.util.Log.d("CreateGroupActivity", "CreateGroupActivity setup completed");
        } catch (Exception e) {
            android.util.Log.e("CreateGroupActivity", "Error in onCreate", e);
            Toast.makeText(this, "Error loading page: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        
        // Handle back navigation
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupClickListeners() {
        binding.btnCreateGroup.setOnClickListener(v -> {
            if (validateInput()) {
                createGroup();
            }
        });
    }

    private boolean validateInput() {
        String groupName = binding.etGroupName.getText().toString().trim();

        // Reset error
        binding.tilGroupName.setError(null);

        if (TextUtils.isEmpty(groupName)) {
            binding.tilGroupName.setError(getString(R.string.field_required));
            return false;
        }

        if (groupName.length() < 3) {
            binding.tilGroupName.setError("Group name must be at least 3 characters");
            return false;
        }

        return true;
    }

    private void createGroup() {
        try {
            String groupName = binding.etGroupName.getText().toString().trim();
            
            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String currentUserId = mAuth.getCurrentUser().getUid();
            android.util.Log.d("CreateGroupActivity", "Creating group: " + groupName + " for user: " + currentUserId);

            showLoading(true);

            // Create members list with current user
            List<String> members = new ArrayList<>();
            members.add(currentUserId);

            // Create group object
            Group group = new Group(groupName, members, currentUserId);

            // Save to both old and new database structures for compatibility
            String groupId = database.child("groups").push().getKey();
            if (groupId != null) {
                group.setId(groupId);
                android.util.Log.d("CreateGroupActivity", "Saving group with ID: " + groupId);
                
                // Save to old structure (for backward compatibility)
                database.child("groups").child(groupId)
                        .setValue(group)
                        .addOnSuccessListener(aVoid -> {
                            android.util.Log.d("CreateGroupActivity", "Group saved to old structure");
                            
                            // Also save to new user-specific structure
                            String userEmail = mAuth.getCurrentUser().getEmail();
                            if (userEmail != null) {
                                String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
                                
                                if (encodedEmail == null) {
                                    android.util.Log.e("CreateGroupActivity", "Failed to encode user email");
                                    showLoading(false);
                                    Toast.makeText(CreateGroupActivity.this, "Group created successfully!", Toast.LENGTH_SHORT).show();
                                    finish();
                                    return;
                                }
                                
                                // Create complete group structure for user-specific storage
                                java.util.Map<String, Object> groupData = new java.util.HashMap<>();
                                groupData.put("groupName", groupName);
                                groupData.put("createdBy", userEmail);
                                groupData.put("createdAt", System.currentTimeMillis());
                                
                                // Create empty members and expenses structures
                                groupData.put("members", new java.util.HashMap<String, Object>());
                                groupData.put("expenses", new java.util.HashMap<String, Object>());
                                
                                database.child("users").child(encodedEmail).child("groups").child(groupId)
                                        .setValue(groupData)
                                        .addOnSuccessListener(aVoid2 -> {
                                            android.util.Log.d("CreateGroupActivity", "Group metadata saved to user-specific structure");
                                            showLoading(false);
                                            Toast.makeText(this, "Group '" + groupName + "' created successfully!", 
                                                Toast.LENGTH_SHORT).show();
                                            finish();
                                        })
                                        .addOnFailureListener(e -> {
                                            android.util.Log.e("CreateGroupActivity", "Failed to save group metadata", e);
                                            showLoading(false);
                                            Toast.makeText(this, "Group created but metadata save failed: " + e.getMessage(), 
                                                Toast.LENGTH_SHORT).show();
                                            finish(); // Still finish since main group was created
                                        });
                            } else {
                                android.util.Log.e("CreateGroupActivity", "User email is null, cannot save to user-specific structure");
                                showLoading(false);
                                Toast.makeText(this, "Group created successfully!", 
                                    Toast.LENGTH_SHORT).show();
                                finish();
                            }
                        })
                        .addOnFailureListener(e -> {
                            android.util.Log.e("CreateGroupActivity", "Failed to create group", e);
                            showLoading(false);
                            Toast.makeText(this, "Failed to create group: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        });
            } else {
                android.util.Log.e("CreateGroupActivity", "Failed to generate group ID");
                showLoading(false);
                Toast.makeText(this, "Failed to generate group ID", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            android.util.Log.e("CreateGroupActivity", "Error creating group", e);
            showLoading(false);
            Toast.makeText(this, "Error creating group: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }


    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnCreateGroup.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnCreateGroup.setEnabled(true);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
