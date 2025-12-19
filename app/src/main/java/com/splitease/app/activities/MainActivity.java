package com.splitease.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.R;
import com.splitease.app.adapters.GroupsAdapter;
import com.splitease.app.databinding.ActivityMainBinding;
import com.splitease.app.models.Group;
import com.splitease.app.utils.DatabaseUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - Main dashboard showing user's groups
 * Displays list of groups user is a member of
 */
public class MainActivity extends AppCompatActivity implements GroupsAdapter.OnGroupClickListener {

    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    private GroupsAdapter groupsAdapter;
    private List<Group> groupsList;
    private ValueEventListener groupsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();

        // Always check if user is logged in (enforces login on app start)
        if (mAuth.getCurrentUser() == null) {
            android.util.Log.d("MainActivity", "No user logged in, redirecting to login");
            navigateToLogin();
            return;
        }

        android.util.Log.d("MainActivity", "User is logged in: " + mAuth.getCurrentUser().getEmail());
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        loadGroups();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
    }

    private void setupRecyclerView() {
        groupsList = new ArrayList<>();
        groupsAdapter = new GroupsAdapter(groupsList, this);
        binding.rvGroups.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGroups.setAdapter(groupsAdapter);
    }

    private void setupClickListeners() {
        // FAB click to create new group
        binding.fabCreateGroup.setOnClickListener(v -> {
            android.util.Log.d("MainActivity", "Create Group FAB clicked");
            
            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                navigateToLogin();
                return;
            }
            
            try {
                Intent intent = new Intent(MainActivity.this, CreateGroupActivity.class);
                android.util.Log.d("MainActivity", "Starting CreateGroupActivity");
                startActivity(intent);
            } catch (Exception e) {
                android.util.Log.e("MainActivity", "Error starting CreateGroupActivity", e);
                Toast.makeText(this, "Error opening create group page: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadGroups() {
        try {
            if (mAuth.getCurrentUser() == null) {
                android.util.Log.e("MainActivity", "User not authenticated, cannot load groups");
                navigateToLogin();
                return;
            }
            
            String userEmail = mAuth.getCurrentUser().getEmail();
            if (userEmail == null) {
                android.util.Log.e("MainActivity", "User email is null");
                Toast.makeText(this, "User email not found", Toast.LENGTH_SHORT).show();
                return;
            }
            
            android.util.Log.d("MainActivity", "Loading groups for user: " + userEmail);
            showLoading(true);

            // Load groups from user-specific database path
            String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
            
            if (encodedEmail == null) {
                android.util.Log.e("MainActivity", "Failed to encode user email");
                showLoading(false);
                return;
            }
            String databasePath = "users/" + encodedEmail + "/groups";
            android.util.Log.d("MainActivity", "Loading groups from database path: " + databasePath);
            
            DatabaseReference groupsRef = database.child("users").child(encodedEmail).child("groups");
            
            groupsListener = new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            try {
                                showLoading(false);
                                groupsList.clear();
                                
                                android.util.Log.d("MainActivity", "Groups snapshot count: " + dataSnapshot.getChildrenCount());
                                
                                for (DataSnapshot groupSnapshot : dataSnapshot.getChildren()) {
                                    try {
                                        String groupId = groupSnapshot.getKey();
                                        android.util.Log.d("MainActivity", "Processing group: " + groupId);
                                        android.util.Log.d("MainActivity", "Group has members: " + groupSnapshot.hasChild("members"));
                                        android.util.Log.d("MainActivity", "Group has expenses: " + groupSnapshot.hasChild("expenses"));
                                        android.util.Log.d("MainActivity", "Group has groupName: " + groupSnapshot.hasChild("groupName"));
                                        
                                        // Since we're loading from user-specific path, we know this user owns these groups
                                        // Check if the group has basic structure (members, expenses, or at least a groupName)
                                        if (groupSnapshot.hasChild("members") || groupSnapshot.hasChild("expenses") || groupSnapshot.hasChild("groupName")) {
                                            // Try to get group name from metadata, fallback to generated name
                                            String displayName = "My Group";
                                            if (groupSnapshot.hasChild("groupName")) {
                                                String storedName = groupSnapshot.child("groupName").getValue(String.class);
                                                if (storedName != null && !storedName.trim().isEmpty()) {
                                                    displayName = storedName;
                                                }
                                            } else {
                                                // Generate a name based on creation time or group ID
                                                displayName = "Group " + groupId.substring(0, Math.min(8, groupId.length()));
                                            }
                                            
                                            // Count members
                                            int memberCount = 0;
                                            if (groupSnapshot.hasChild("members")) {
                                                memberCount = (int) groupSnapshot.child("members").getChildrenCount();
                                            }
                                            
                                            // Count expenses  
                                            int expenseCount = 0;
                                            if (groupSnapshot.hasChild("expenses")) {
                                                expenseCount = (int) groupSnapshot.child("expenses").getChildrenCount();
                                            }
                                            
                                            android.util.Log.d("MainActivity", "Group '" + displayName + "' has " + memberCount + " members and " + expenseCount + " expenses");
                                            
                                            // Create group with current user as member
                                            List<String> membersList = new ArrayList<>();
                                            membersList.add(mAuth.getCurrentUser().getUid());
                                            
                                            Group group = new Group(displayName, membersList, userEmail);
                                            group.setId(groupId);
                                            
                                            // Get creation time if available
                                            if (groupSnapshot.hasChild("createdAt")) {
                                                Long createdAt = groupSnapshot.child("createdAt").getValue(Long.class);
                                                if (createdAt != null) {
                                                    group.setCreatedAt(createdAt);
                                                }
                                            } else {
                                                group.setCreatedAt(System.currentTimeMillis());
                                            }
                                            
                                            groupsList.add(group);
                                            android.util.Log.d("MainActivity", "Added group: " + displayName);
                                        } else {
                                            android.util.Log.d("MainActivity", "Skipping group " + groupId + " - no valid structure");
                                        }
                                    } catch (Exception e) {
                                        android.util.Log.e("MainActivity", "Error parsing group", e);
                                    }
                                }
                                
                                groupsAdapter.notifyDataSetChanged();
                                updateEmptyState();
                                android.util.Log.d("MainActivity", "Final groups count: " + groupsList.size());
                            } catch (Exception e) {
                                android.util.Log.e("MainActivity", "Error processing groups data", e);
                                showLoading(false);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            android.util.Log.e("MainActivity", "Database error: " + databaseError.getMessage());
                            showLoading(false);
                            Toast.makeText(MainActivity.this, "Error loading groups: " + databaseError.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    }
            };
            
            groupsRef.addValueEventListener(groupsListener);
        } catch (Exception e) {
            android.util.Log.e("MainActivity", "Error in loadGroups", e);
            showLoading(false);
            Toast.makeText(this, "Error loading groups: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void updateEmptyState() {
        if (groupsList.isEmpty()) {
            binding.rvGroups.setVisibility(View.GONE);
            binding.llEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.rvGroups.setVisibility(View.VISIBLE);
            binding.llEmptyState.setVisibility(View.GONE);
        }
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onGroupClick(Group group) {
        // Navigate to group details
        Intent intent = new Intent(MainActivity.this, GroupDetailsActivity.class);
        intent.putExtra("groupId", group.getId());
        intent.putExtra("groupName", group.getGroupName());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_refresh) {
            android.util.Log.d("MainActivity", "Manual refresh triggered");
            Toast.makeText(this, "Refreshing groups...", Toast.LENGTH_SHORT).show();
            loadGroups();
            return true;
        } else if (id == R.id.action_profile) {
            // TODO: Navigate to profile activity
            Toast.makeText(this, "Profile coming soon", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_logout) {
            logout();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        mAuth.signOut();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Check authentication every time activity resumes
        if (mAuth.getCurrentUser() == null) {
            android.util.Log.d("MainActivity", "User not authenticated on resume, redirecting to login");
            navigateToLogin();
        } else {
            android.util.Log.d("MainActivity", "User authenticated on resume: " + mAuth.getCurrentUser().getEmail());
            // Refresh groups list when returning to this activity
            android.util.Log.d("MainActivity", "Refreshing groups list on resume");
            loadGroups();
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Remove listeners to prevent memory leaks
        if (groupsListener != null && mAuth.getCurrentUser() != null) {
            String userEmail = mAuth.getCurrentUser().getEmail();
            if (userEmail != null) {
                String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
                if (encodedEmail != null) {
                    DatabaseReference groupsRef = database.child("users").child(encodedEmail).child("groups");
                    groupsRef.removeEventListener(groupsListener);
                    android.util.Log.d("MainActivity", "Removed groups listener");
                }
            }
        }
        
        binding = null;
    }
}
