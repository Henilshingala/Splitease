package com.splitease.app.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.R;
import com.splitease.app.adapters.MemberListAdapter;
import com.splitease.app.databinding.ActivityAddMemberBinding;
import com.splitease.app.models.Group;
import com.splitease.app.models.Member;
import com.splitease.app.utils.DatabaseUtils;
import com.splitease.app.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AddMemberActivity - Allows users to manually add members to a group by name and mobile
 * Members are stored persistently and associated with the user's email
 */
public class AddMemberActivity extends AppCompatActivity implements MemberListAdapter.OnMemberActionListener {

    private ActivityAddMemberBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    private FirebaseUser currentUser;
    
    private String groupId;
    private String groupName;
    private String userEmail;
    private Group currentGroup;
    
    private MemberListAdapter memberAdapter;
    private List<Member> membersList;
    private ValueEventListener membersListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.d("AddMemberActivity", "onCreate called");
        
        try {
            binding = ActivityAddMemberBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            android.util.Log.d("AddMemberActivity", "Layout inflated successfully");

            // Initialize Firebase
            mAuth = FirebaseAuth.getInstance();
            database = FirebaseDatabase.getInstance().getReference();
            currentUser = mAuth.getCurrentUser();
            
            if (currentUser == null) {
                android.util.Log.e("AddMemberActivity", "User not authenticated");
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            userEmail = currentUser.getEmail();
            android.util.Log.d("AddMemberActivity", "User email: " + userEmail);

            // Get data from intent
            getIntentData();
            android.util.Log.d("AddMemberActivity", "Intent data retrieved: groupId=" + groupId + ", groupName=" + groupName);
            
            setupToolbar();
            setupRecyclerView();
            setupClickListeners();
            
            // Test Firebase connectivity
            testFirebaseConnection();
            
            loadGroupMembers();
            
            android.util.Log.d("AddMemberActivity", "AddMemberActivity setup completed");
        } catch (Exception e) {
            android.util.Log.e("AddMemberActivity", "Error in onCreate", e);
            Toast.makeText(this, "Error loading page: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void getIntentData() {
        groupId = getIntent().getStringExtra("groupId");
        groupName = getIntent().getStringExtra("groupName");
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        
        // Handle back navigation
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        membersList = new ArrayList<>();
        memberAdapter = new MemberListAdapter(membersList, this);
        binding.rvMembers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMembers.setAdapter(memberAdapter);
    }

    private void setupClickListeners() {
        binding.btnAddMember.setOnClickListener(v -> {
            if (validateInputs()) {
                addMember();
            }
        });
        
        // Clear errors when user starts typing
        binding.etMemberName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilMemberName.setError(null);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        binding.etMemberMobile.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tilMemberMobile.setError(null);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    /**
     * Load group members with real-time updates
     * Members are stored under: users/{userEmail}/groups/{groupId}/members/{memberId}
     */
    private void loadGroupMembers() {
        if (groupId == null || groupId.isEmpty()) {
            android.util.Log.e("AddMemberActivity", "Invalid group ID");
            Toast.makeText(this, "Invalid group ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        if (userEmail == null || userEmail.isEmpty()) {
            android.util.Log.e("AddMemberActivity", "User email is null");
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        showLoading(true);
        android.util.Log.d("AddMemberActivity", "Loading members for user: " + userEmail + ", group: " + groupId);
        
        // Create database path: users/{encodedEmail}/groups/{groupId}/members
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        
        if (encodedEmail == null) {
            android.util.Log.e("AddMemberActivity", "Failed to encode user email");
            showLoading(false);
            finish();
            return;
        }
        DatabaseReference membersRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("members");
        
        // Set up real-time listener
        membersListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                android.util.Log.d("AddMemberActivity", "Members data changed. Exists: " + dataSnapshot.exists());
                android.util.Log.d("AddMemberActivity", "Members count: " + dataSnapshot.getChildrenCount());
                
                membersList.clear();
                showLoading(false);
                
                if (!dataSnapshot.exists() || dataSnapshot.getChildrenCount() == 0) {
                    android.util.Log.d("AddMemberActivity", "No members found");
                    memberAdapter.notifyDataSetChanged();
                    updateEmptyState();
                    return;
                }
                
                for (DataSnapshot memberSnapshot : dataSnapshot.getChildren()) {
                    try {
                        Member member = memberSnapshot.getValue(Member.class);
                        if (member != null) {
                            android.util.Log.d("AddMemberActivity", "Loaded member: " + member.getName() + " - " + member.getMobile());
                            membersList.add(member);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("AddMemberActivity", "Error parsing member data", e);
                    }
                }
                
                android.util.Log.d("AddMemberActivity", "Final members list size: " + membersList.size());
                memberAdapter.notifyDataSetChanged();
                updateEmptyState();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                android.util.Log.e("AddMemberActivity", "Error loading members: " + databaseError.getMessage());
                showLoading(false);
                Toast.makeText(AddMemberActivity.this, "Error loading members: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                updateEmptyState();
            }
        };
        
        membersRef.addValueEventListener(membersListener);
    }


    /**
     * Test Firebase connectivity and permissions
     */
    private void testFirebaseConnection() {
        android.util.Log.d("AddMemberActivity", "Testing Firebase connection...");
        
        // Test basic write permission
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        DatabaseReference testRef = database.child("users").child(encodedEmail).child("test");
        
        testRef.setValue("connection_test_" + System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("AddMemberActivity", "Firebase connection test: SUCCESS");
                    // Clean up test data
                    testRef.removeValue();
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("AddMemberActivity", "Firebase connection test: FAILED", e);
                    Toast.makeText(this, "Firebase connection issue: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private boolean validateInputs() {
        String name = DatabaseUtils.sanitizeInput(binding.etMemberName.getText().toString());
        String mobile = DatabaseUtils.sanitizeInput(binding.etMemberMobile.getText().toString());

        boolean isValid = true;

        if (name.isEmpty()) {
            binding.tilMemberName.setError("Member name is required");
            isValid = false;
        } else if (name.length() < 2) {
            binding.tilMemberName.setError("Member name must be at least 2 characters");
            isValid = false;
        } else if (name.length() > 50) {
            binding.tilMemberName.setError("Member name is too long");
            isValid = false;
        }

        if (mobile.isEmpty()) {
            binding.tilMemberMobile.setError("Mobile number is required");
            isValid = false;
        } else if (!ValidationUtils.isValidMobile(mobile)) {
            binding.tilMemberMobile.setError("Please enter a valid mobile number");
            isValid = false;
        }

        // Check if member already exists
        for (Member existingMember : membersList) {
            if (existingMember.getMobile().equals(mobile)) {
                binding.tilMemberMobile.setError("Member with this mobile number already exists");
                isValid = false;
                break;
            }
        }

        // Validate group ID for security
        if (!DatabaseUtils.isValidGroupId(groupId)) {
            android.util.Log.e("AddMemberActivity", "Invalid group ID detected");
            Toast.makeText(this, "Invalid group data", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        return isValid;
    }

    private void addMember() {
        String name = DatabaseUtils.sanitizeInput(binding.etMemberName.getText().toString());
        String mobile = DatabaseUtils.sanitizeInput(binding.etMemberMobile.getText().toString());

        // Additional validation
        if (userEmail == null || userEmail.isEmpty()) {
            android.util.Log.e("AddMemberActivity", "User email is null or empty");
            Toast.makeText(this, "Authentication error. Please login again.", Toast.LENGTH_LONG).show();
            return;
        }
        
        if (groupId == null || groupId.isEmpty()) {
            android.util.Log.e("AddMemberActivity", "Group ID is null or empty");
            Toast.makeText(this, "Group ID error. Please try again.", Toast.LENGTH_LONG).show();
            return;
        }

        Member newMember = new Member(name, mobile);
        
        showLoading(true);
        android.util.Log.d("AddMemberActivity", "Adding member: " + name + " - " + mobile);
        android.util.Log.d("AddMemberActivity", "User email: " + userEmail);
        android.util.Log.d("AddMemberActivity", "Group ID: " + groupId);
        android.util.Log.d("AddMemberActivity", "Member ID: " + newMember.getId());

        // Save member to user-specific database path
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        android.util.Log.d("AddMemberActivity", "Encoded email: " + encodedEmail);
        
        String databasePath = "users/" + encodedEmail + "/groups/" + groupId + "/members/" + newMember.getId();
        android.util.Log.d("AddMemberActivity", "Database path: " + databasePath);
        
        DatabaseReference memberRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("members").child(newMember.getId());
        
        memberRef.setValue(newMember)
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("AddMemberActivity", "Member saved successfully: " + name);
                    showLoading(false);
                    
                    // Clear input fields
                    binding.etMemberName.setText("");
                    binding.etMemberMobile.setText("");
                    
                    Toast.makeText(this, "Member added successfully: " + name, Toast.LENGTH_SHORT).show();
                    
                    // Note: No need to manually update the list as the ValueEventListener will handle it
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("AddMemberActivity", "Failed to add member. Error details:", e);
                    android.util.Log.e("AddMemberActivity", "Error message: " + e.getMessage());
                    android.util.Log.e("AddMemberActivity", "Error class: " + e.getClass().getSimpleName());
                    
                    showLoading(false);
                    
                    String errorMessage = "Failed to add member: " + e.getMessage();
                    if (e.getMessage() != null && e.getMessage().contains("permission")) {
                        errorMessage = "Permission denied. Please check Firebase database rules.";
                    } else if (e.getMessage() != null && e.getMessage().contains("network")) {
                        errorMessage = "Network error. Please check your internet connection.";
                    }
                    
                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
                });
    }

    @Override
    public void onRemoveMember(Member member) {
        android.util.Log.d("AddMemberActivity", "Removing member: " + member.getName());
        
        // Remove member from user-specific database path
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        DatabaseReference memberRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("members").child(member.getId());
        
        memberRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("AddMemberActivity", "Member removed successfully: " + member.getName());
                    Toast.makeText(this, "Member removed: " + member.getName(), Toast.LENGTH_SHORT).show();
                    // Note: No need to manually update the list as the ValueEventListener will handle it
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("AddMemberActivity", "Failed to remove member", e);
                    Toast.makeText(this, "Failed to remove member: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateEmptyState() {
        if (membersList.isEmpty()) {
            binding.rvMembers.setVisibility(View.GONE);
            binding.llEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.rvMembers.setVisibility(View.VISIBLE);
            binding.llEmptyState.setVisibility(View.GONE);
        }
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        android.util.Log.d("AddMemberActivity", "onResume called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        android.util.Log.d("AddMemberActivity", "onDestroy called");
        
        // Remove the real-time listener to prevent memory leaks
        if (membersListener != null && userEmail != null && groupId != null) {
            String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
            DatabaseReference membersRef = DatabaseUtils.getGroupMembersRef(encodedEmail, groupId);
            membersRef.removeEventListener(membersListener);
            android.util.Log.d("AddMemberActivity", "Removed members listener");
        }
        
        binding = null;
    }
}
