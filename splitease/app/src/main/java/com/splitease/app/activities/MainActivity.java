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
import com.splitease.app.utils.FirestoreTestUtils;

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
        
        // Test Firestore connection (for debugging)
        FirestoreTestUtils.testFirestoreConnection();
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
            
            String currentUserId = mAuth.getCurrentUser().getUid();
            android.util.Log.d("MainActivity", "Loading groups for user: " + currentUserId);
            showLoading(true);

            // Query groups where current user is a member
            database.child("groups")
                    .orderByChild("createdAt")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            try {
                                showLoading(false);
                                groupsList.clear();
                                
                                android.util.Log.d("MainActivity", "Groups snapshot count: " + dataSnapshot.getChildrenCount());
                                
                                for (DataSnapshot groupSnapshot : dataSnapshot.getChildren()) {
                                    try {
                                        // Try to parse group manually to handle data structure issues
                                        String groupId = groupSnapshot.getKey();
                                        android.util.Log.d("MainActivity", "Processing group: " + groupId);
                                        
                                        String groupName = null;
                                        String createdBy = null;
                                        Long createdAt = null;
                                        
                                        try {
                                            groupName = groupSnapshot.child("groupName").getValue(String.class);
                                            createdBy = groupSnapshot.child("createdBy").getValue(String.class);
                                            createdAt = groupSnapshot.child("createdAt").getValue(Long.class);
                                        } catch (Exception e) {
                                            android.util.Log.w("MainActivity", "Error parsing basic group data for " + groupId, e);
                                            continue; // Skip this group if basic data can't be parsed
                                        }
                                        
                                        // Handle members - could be List or HashMap
                                        List<String> membersList = new ArrayList<>();
                                        DataSnapshot membersSnapshot = groupSnapshot.child("members");
                                        
                                        if (membersSnapshot.exists()) {
                                            android.util.Log.d("MainActivity", "Members data exists for group: " + groupId);
                                            for (DataSnapshot memberSnapshot : membersSnapshot.getChildren()) {
                                                try {
                                                    // Try to get as String first (user ID)
                                                    String memberId = memberSnapshot.getValue(String.class);
                                                    if (memberId != null && !memberId.trim().isEmpty()) {
                                                        membersList.add(memberId);
                                                        android.util.Log.d("MainActivity", "Added member: " + memberId);
                                                    }
                                                } catch (Exception e) {
                                                    // If String conversion fails, try to get the key instead
                                                    String memberKey = memberSnapshot.getKey();
                                                    if (memberKey != null && !memberKey.trim().isEmpty()) {
                                                        membersList.add(memberKey);
                                                        android.util.Log.d("MainActivity", "Added member key: " + memberKey);
                                                    }
                                                }
                                            }
                                        }
                                        
                                        android.util.Log.d("MainActivity", "Group " + groupName + " has " + membersList.size() + " members");
                                        android.util.Log.d("MainActivity", "Current user: " + currentUserId + ", is member: " + membersList.contains(currentUserId));
                                        
                                        // Check if current user is a member
                                        if (groupName != null && !groupName.trim().isEmpty() && membersList.contains(currentUserId)) {
                                            Group group = new Group(groupName, membersList, createdBy);
                                            group.setId(groupId);
                                            if (createdAt != null) {
                                                group.setCreatedAt(createdAt);
                                            }
                                            groupsList.add(group);
                                            android.util.Log.d("MainActivity", "Added group: " + group.getGroupName() + " with " + membersList.size() + " members");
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
                    });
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
        
        if (id == R.id.action_profile) {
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
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
