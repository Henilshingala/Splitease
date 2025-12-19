package com.splitease.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.R;
import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseUser;
import com.splitease.app.adapters.ExpensesAdapter;
import com.splitease.app.adapters.MembersAdapter;
import com.splitease.app.databinding.ActivityGroupDetailsBinding;
import com.splitease.app.models.Expense;
import com.splitease.app.models.Group;
import com.splitease.app.models.Member;
import com.splitease.app.models.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * GroupDetailsActivity - Shows group details with expenses and members tabs
 */
public class GroupDetailsActivity extends AppCompatActivity {

    private ActivityGroupDetailsBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    private FirebaseUser currentUser;
    private String userEmail;
    
    private String groupId;
    private String groupName;
    private Group currentGroup;
    
    private ExpensesAdapter expensesAdapter;
    private MembersAdapter membersAdapter;
    private List<Expense> expensesList;
    private List<User> membersList;
    private List<Member> groupMembersList; // New list for Member objects
    private Map<String, User> usersMap; // Cache for user data

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
        currentUser = mAuth.getCurrentUser();
        
        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        userEmail = currentUser.getEmail();

        // Initialize lists
        expensesList = new ArrayList<>();
        membersList = new ArrayList<>();
        groupMembersList = new ArrayList<>();
        usersMap = new HashMap<>();

        // Get intent data
        getIntentData();
        
        setupToolbar();
        setupTabs();
        setupRecyclerViews();
        setupClickListeners();
        
        // Load data
        loadGroupData(); // This will call loadMembers() after group is loaded
        loadExpenses();
    }

    private void getIntentData() {
        Intent intent = getIntent();
        groupId = intent.getStringExtra("groupId");
        groupName = intent.getStringExtra("groupName");
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        binding.toolbar.setTitle(groupName);
        
        // Handle back navigation
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                if (position == 0) {
                    // Expenses tab
                    binding.expensesContent.setVisibility(View.VISIBLE);
                    binding.membersContent.setVisibility(View.GONE);
                } else {
                    // Members tab
                    binding.expensesContent.setVisibility(View.GONE);
                    binding.membersContent.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerViews() {
        expensesList = new ArrayList<>();
        membersList = new ArrayList<>();
        usersMap = new HashMap<>();

        // Setup expenses RecyclerView
        expensesAdapter = new ExpensesAdapter(expensesList, usersMap, mAuth.getCurrentUser().getUid());
        expensesAdapter.setOnExpenseActionListener(new ExpensesAdapter.OnExpenseActionListener() {
            @Override
            public void onSettleExpense(Expense expense) {
                settleExpense(expense);
            }
        });
        binding.rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        binding.rvExpenses.setAdapter(expensesAdapter);

        // Setup members RecyclerView
        membersAdapter = new MembersAdapter(membersList, currentGroup);
        binding.rvMembers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMembers.setAdapter(membersAdapter);
        
        android.util.Log.d("GroupDetailsActivity", "Members RecyclerView setup complete");
        
        // Add a simple test to verify RecyclerView is working
        addTestMemberToVerifyUI();
    }

    private void setupClickListeners() {
        // Add expense FAB
        binding.fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(GroupDetailsActivity.this, AddExpenseActivity.class);
            intent.putExtra("groupId", groupId);
            intent.putExtra("groupName", groupName);
            startActivity(intent);
        });

        // Add member FAB
        binding.fabAddMember.setOnClickListener(v -> {
            android.util.Log.d("GroupDetailsActivity", "Add Member FAB clicked");
            android.util.Log.d("GroupDetailsActivity", "GroupId: " + groupId + ", GroupName: " + groupName);
            
            // Show a toast to confirm click is registered
            Toast.makeText(this, "Opening Add Member page...", Toast.LENGTH_SHORT).show();
            
            if (groupId == null || groupId.isEmpty()) {
                Toast.makeText(this, "Error: Group ID is missing", Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                Intent intent = new Intent(GroupDetailsActivity.this, AddMemberActivity.class);
                intent.putExtra("groupId", groupId);
                intent.putExtra("groupName", groupName);
                android.util.Log.d("GroupDetailsActivity", "Starting AddMemberActivity");
                startActivity(intent);
                android.util.Log.d("GroupDetailsActivity", "startActivity called successfully");
            } catch (Exception e) {
                android.util.Log.e("GroupDetailsActivity", "Error starting AddMemberActivity", e);
                Toast.makeText(this, "Error opening add member page: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

    }

    private void loadGroupData() {
        android.util.Log.d("GroupDetailsActivity", "Loading group data for: " + groupId);
        database.child("groups").child(groupId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            try {
                                // Parse group data manually to handle structure issues
                                String groupName = dataSnapshot.child("groupName").getValue(String.class);
                                String createdBy = dataSnapshot.child("createdBy").getValue(String.class);
                                Long createdAt = dataSnapshot.child("createdAt").getValue(Long.class);
                                
                                // Handle members - could be List or HashMap
                                List<String> membersList = new ArrayList<>();
                                DataSnapshot membersSnapshot = dataSnapshot.child("members");
                                
                                if (membersSnapshot.exists()) {
                                    for (DataSnapshot memberSnapshot : membersSnapshot.getChildren()) {
                                        String memberId = memberSnapshot.getValue(String.class);
                                        if (memberId != null) {
                                            membersList.add(memberId);
                                        }
                                    }
                                }
                                
                                if (groupName != null) {
                                    currentGroup = new Group(groupName, membersList, createdBy);
                                    currentGroup.setId(groupId);
                                    if (createdAt != null) {
                                        currentGroup.setCreatedAt(createdAt);
                                    }
                                    
                                    android.util.Log.d("GroupDetailsActivity", "Group loaded: " + groupName + " with " + membersList.size() + " members");
                                    membersAdapter.setGroup(currentGroup);
                                    
                                    // Now load the member details using new method
                                    loadMembersFromNewStructure();
                                }
                            } catch (Exception e) {
                                android.util.Log.e("GroupDetailsActivity", "Error parsing group data", e);
                                Toast.makeText(GroupDetailsActivity.this, "Error loading group: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            android.util.Log.e("GroupDetailsActivity", "Group not found");
                            Toast.makeText(GroupDetailsActivity.this, "Group not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        android.util.Log.e("GroupDetailsActivity", "Database error: " + databaseError.getMessage());
                        Toast.makeText(GroupDetailsActivity.this, "Error loading group data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadExpenses() {
        if (userEmail == null || groupId == null) {
            android.util.Log.e("GroupDetailsActivity", "User email or group ID is null for expense loading");
            updateExpensesEmptyState();
            return;
        }

        showLoading(true);
        android.util.Log.d("GroupDetailsActivity", "Loading expenses from new structure for user: " + userEmail + ", group: " + groupId);

        // Load expenses from user-specific database path
        String encodedEmail = encodeEmailForFirebase(userEmail);
        DatabaseReference expensesRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("expenses");

        expensesRef.orderByChild("timestamp")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        android.util.Log.d("GroupDetailsActivity", "Expenses data exists: " + dataSnapshot.exists());
                        android.util.Log.d("GroupDetailsActivity", "Expenses count: " + dataSnapshot.getChildrenCount());
                        
                        showLoading(false);
                        expensesList.clear();
                        
                        if (dataSnapshot.exists() && dataSnapshot.getChildrenCount() > 0) {
                            for (DataSnapshot expenseSnapshot : dataSnapshot.getChildren()) {
                                try {
                                    Expense expense = expenseSnapshot.getValue(Expense.class);
                                    if (expense != null) {
                                        expense.setId(expenseSnapshot.getKey());
                                        expensesList.add(expense);
                                        android.util.Log.d("GroupDetailsActivity", "Loaded expense: " + expense.getExpenseName() + " - $" + expense.getAmount());
                                    }
                                } catch (Exception e) {
                                    android.util.Log.e("GroupDetailsActivity", "Error parsing expense data", e);
                                }
                            }
                        } else {
                            android.util.Log.d("GroupDetailsActivity", "No expenses found");
                        }
                        
                        android.util.Log.d("GroupDetailsActivity", "Final expenses list size: " + expensesList.size());
                        expensesAdapter.notifyDataSetChanged();
                        updateExpensesEmptyState();
                        
                        // Show success message if expenses were loaded
                        if (!expensesList.isEmpty()) {
                            Toast.makeText(GroupDetailsActivity.this, 
                                "Loaded " + expensesList.size() + " expenses", 
                                Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        android.util.Log.e("GroupDetailsActivity", "Error loading expenses: " + databaseError.getMessage());
                        showLoading(false);
                        Toast.makeText(GroupDetailsActivity.this, "Error loading expenses: " + databaseError.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                        updateExpensesEmptyState();
                    }
                });
    }

    private void loadMembers() {
        android.util.Log.d("GroupDetailsActivity", "=== LOADING MEMBERS START ===");
        
        if (currentGroup == null) {
            android.util.Log.e("GroupDetailsActivity", "Current group is null!");
            updateMembersEmptyState();
            return;
        }
        
        if (currentGroup.getMembers() == null) {
            android.util.Log.e("GroupDetailsActivity", "Group members list is null!");
            updateMembersEmptyState();
            return;
        }

        android.util.Log.d("GroupDetailsActivity", "Loading " + currentGroup.getMembers().size() + " members");
        android.util.Log.d("GroupDetailsActivity", "Member IDs: " + currentGroup.getMembers().toString());
        
        // Clear existing data
        membersList.clear();
        usersMap.clear();
        
        // Immediately update UI to show we're loading
        runOnUiThread(() -> {
            membersAdapter.notifyDataSetChanged();
            android.util.Log.d("GroupDetailsActivity", "Cleared members list, adapter notified");
        });

        // Track loading progress
        final int totalMembers = currentGroup.getMembers().size();
        final int[] loadedCount = {0};

        for (String memberId : currentGroup.getMembers()) {
            android.util.Log.d("GroupDetailsActivity", "Loading member: " + memberId);
            database.child("users").child(memberId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            android.util.Log.d("GroupDetailsActivity", "Member data exists: " + dataSnapshot.exists());
                            if (dataSnapshot.exists()) {
                                try {
                                    User user = dataSnapshot.getValue(User.class);
                                    if (user != null) {
                                        // Set the UID if it's not set
                                        if (user.getUid() == null || user.getUid().isEmpty()) {
                                            user.setUid(memberId);
                                        }
                                        android.util.Log.d("GroupDetailsActivity", "Loaded user: " + user.getUsername() + " with UID: " + user.getUid());
                                        usersMap.put(memberId, user);
                                        
                                        // Add to members list if not already present
                                        boolean exists = false;
                                        for (User existingUser : membersList) {
                                            if (existingUser.getUid() != null && existingUser.getUid().equals(memberId)) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        
                                        if (!exists) {
                                            membersList.add(user);
                                            android.util.Log.d("GroupDetailsActivity", "Added member to list. Total: " + membersList.size());
                                        }
                                        
                                        // Increment loaded count and check if all done
                                        loadedCount[0]++;
                                        android.util.Log.d("GroupDetailsActivity", "Loaded " + loadedCount[0] + " of " + totalMembers + " members");
                                        
                                        // Force UI update on main thread
                                        runOnUiThread(() -> {
                                            membersAdapter.notifyDataSetChanged();
                                            updateMembersEmptyState();
                                            expensesAdapter.notifyDataSetChanged();
                                            
                                            if (loadedCount[0] == totalMembers) {
                                                android.util.Log.d("GroupDetailsActivity", "=== ALL MEMBERS LOADED ===");
                                                android.util.Log.d("GroupDetailsActivity", "Final member count: " + membersList.size());
                                            }
                                        });
                                    }
                                } catch (Exception e) {
                                    android.util.Log.e("GroupDetailsActivity", "Error parsing user data", e);
                                    loadedCount[0]++;
                                    runOnUiThread(() -> {
                                        if (loadedCount[0] == totalMembers) {
                                            android.util.Log.d("GroupDetailsActivity", "=== ALL MEMBERS PROCESSED (with errors) ===");
                                            membersAdapter.notifyDataSetChanged();
                                            updateMembersEmptyState();
                                        }
                                    });
                                }
                            } else {
                                android.util.Log.w("GroupDetailsActivity", "User not found: " + memberId);
                                loadedCount[0]++;
                                runOnUiThread(() -> {
                                    if (loadedCount[0] == totalMembers) {
                                        android.util.Log.d("GroupDetailsActivity", "=== ALL MEMBERS PROCESSED (some missing) ===");
                                        membersAdapter.notifyDataSetChanged();
                                        updateMembersEmptyState();
                                    }
                                });
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            android.util.Log.e("GroupDetailsActivity", "Error loading member: " + databaseError.getMessage());
                            Toast.makeText(GroupDetailsActivity.this, "Error loading member data", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
        
    }
    
    // Simple direct method to load members synchronously
    private void loadMembersDirectly() {
        android.util.Log.d("GroupDetailsActivity", "=== DIRECT MEMBER LOADING ===");
        
        if (currentGroup == null || currentGroup.getMembers() == null || currentGroup.getMembers().isEmpty()) {
            android.util.Log.e("GroupDetailsActivity", "No members to load");
            updateMembersEmptyState();
            return;
        }
        
        // Clear and add current user first
        membersList.clear();
        String currentUserId = mAuth.getCurrentUser().getUid();
        
        // Add current user immediately
        User currentUser = new User();
        currentUser.setUid(currentUserId);
        currentUser.setUsername("You");
        currentUser.setEmail(mAuth.getCurrentUser().getEmail());
        membersList.add(currentUser);
        
        android.util.Log.d("GroupDetailsActivity", "Added current user. Total: " + membersList.size());
        
        // Update UI immediately
        runOnUiThread(() -> {
            membersAdapter.notifyDataSetChanged();
            updateMembersEmptyState();
        });
        
        // Load other members
        for (String memberId : currentGroup.getMembers()) {
            if (!memberId.equals(currentUserId)) {
                loadSingleMember(memberId);
            }
        }
    }
    
    private void loadSingleMember(String memberId) {
        database.child("users").child(memberId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            try {
                                User user = dataSnapshot.getValue(User.class);
                                if (user != null) {
                                    user.setUid(memberId);
                                    membersList.add(user);
                                    usersMap.put(memberId, user);
                                    
                                    android.util.Log.d("GroupDetailsActivity", "Loaded member: " + user.getUsername());
                                    
                                    runOnUiThread(() -> {
                                        membersAdapter.notifyDataSetChanged();
                                        updateMembersEmptyState();
                                    });
                                }
                            } catch (Exception e) {
                                android.util.Log.e("GroupDetailsActivity", "Error loading member: " + memberId, e);
                            }
                        }
                    }
                    
                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        android.util.Log.e("GroupDetailsActivity", "Database error loading member: " + memberId);
                    }
                });
    }
    
    private void addTestMemberToVerifyUI() {
        android.util.Log.d("GroupDetailsActivity", "Adding test member to verify UI");
        
        User testUser = new User();
        testUser.setUid("test_123");
        testUser.setUsername("Test Member");
        testUser.setEmail("test@example.com");
        
        membersList.add(testUser);
        
        android.util.Log.d("GroupDetailsActivity", "Test member added. Total members: " + membersList.size());
        
        runOnUiThread(() -> {
            membersAdapter.notifyDataSetChanged();
            updateMembersEmptyState();
            android.util.Log.d("GroupDetailsActivity", "UI updated with test member");
        });
    }

    private void updateExpensesEmptyState() {
        if (expensesList.isEmpty()) {
            binding.rvExpenses.setVisibility(View.GONE);
            binding.llEmptyExpenses.setVisibility(View.VISIBLE);
        } else {
            binding.rvExpenses.setVisibility(View.VISIBLE);
            binding.llEmptyExpenses.setVisibility(View.GONE);
        }
    }

    private void updateMembersEmptyState() {
        android.util.Log.d("GroupDetailsActivity", "Updating members empty state. Members count: " + membersList.size());
        if (membersList.isEmpty()) {
            binding.rvMembers.setVisibility(View.GONE);
            binding.llEmptyMembers.setVisibility(View.VISIBLE);
        } else {
            binding.rvMembers.setVisibility(View.VISIBLE);
            binding.llEmptyMembers.setVisibility(View.GONE);
        }
    }

    private void settleExpense(Expense expense) {
        String currentUserId = mAuth.getCurrentUser().getUid();
        
        // Add current user to settled list
        List<String> settledBy = expense.getSettledBy();
        if (settledBy == null) {
            settledBy = new ArrayList<>();
        }
        
        if (!settledBy.contains(currentUserId)) {
            settledBy.add(currentUserId);
            expense.setSettledBy(settledBy);
            
            // Update in database using new structure
            String encodedEmail = encodeEmailForFirebase(userEmail);
            database.child("users").child(encodedEmail).child("groups").child(groupId).child("expenses").child(expense.getId())
                    .child("settledBy")
                    .setValue(settledBy)
                    .addOnSuccessListener(aVoid -> {
                        android.util.Log.d("GroupDetailsActivity", "Expense settled successfully");
                        Toast.makeText(this, "Expense marked as settled!", Toast.LENGTH_SHORT).show();
                        expensesAdapter.notifyDataSetChanged();
                    })
                    .addOnFailureListener(e -> {
                        android.util.Log.e("GroupDetailsActivity", "Failed to settle expense", e);
                        Toast.makeText(this, "Failed to settle expense", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void showLoading(boolean show) {
        binding.progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    /**
     * Helper method to encode email for Firebase key
     */
    private String encodeEmailForFirebase(String email) {
        return email.replace(".", "_").replace("@", "_at_");
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete_group) {
            showDeleteGroupDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Show dialog to confirm group deletion
     */
    private void showDeleteGroupDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Group")
                .setMessage("Are you sure you want to delete this group?\n\nThis will permanently delete:\n• All group members\n• All expenses\n• All group data\n\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteGroup())
                .setNegativeButton("Cancel", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    /**
     * Delete the group and all associated data
     */
    private void deleteGroup() {
        if (userEmail == null || groupId == null) {
            Toast.makeText(this, "Cannot delete group: missing data", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        android.util.Log.d("GroupDetailsActivity", "Deleting group: " + groupId);

        String encodedEmail = encodeEmailForFirebase(userEmail);
        DatabaseReference groupRef = database.child("users").child(encodedEmail).child("groups").child(groupId);

        groupRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    android.util.Log.d("GroupDetailsActivity", "Group deleted successfully");
                    showLoading(false);
                    Toast.makeText(this, "Group '" + groupName + "' deleted successfully", Toast.LENGTH_LONG).show();
                    
                    // Close this activity and return to previous screen
                    finish();
                })
                .addOnFailureListener(e -> {
                    android.util.Log.e("GroupDetailsActivity", "Failed to delete group", e);
                    showLoading(false);
                    Toast.makeText(this, "Failed to delete group: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    /**
     * Load members from the new user-specific database structure
     * Shows both admin (current user) and all added members
     */
    private void loadMembersFromNewStructure() {
        android.util.Log.d("GroupDetailsActivity", "Loading members from new structure");
        
        if (userEmail == null || groupId == null) {
            android.util.Log.e("GroupDetailsActivity", "User email or group ID is null");
            updateMembersEmptyState();
            return;
        }
        
        // Clear existing data
        membersList.clear();
        groupMembersList.clear();
        
        // First, add the current user (admin) to the members list
        User adminUser = new User();
        adminUser.setUid(currentUser.getUid());
        adminUser.setEmail(userEmail);
        adminUser.setDisplayName(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Admin");
        adminUser.setUsername(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Admin");
        
        membersList.add(adminUser);
        android.util.Log.d("GroupDetailsActivity", "Added admin user: " + adminUser.getDisplayName());
        
        // Load members from user-specific database path
        String encodedEmail = encodeEmailForFirebase(userEmail);
        DatabaseReference membersRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("members");
        
        membersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                android.util.Log.d("GroupDetailsActivity", "Members data exists: " + dataSnapshot.exists());
                android.util.Log.d("GroupDetailsActivity", "Members count: " + dataSnapshot.getChildrenCount());
                
                if (dataSnapshot.exists() && dataSnapshot.getChildrenCount() > 0) {
                    for (DataSnapshot memberSnapshot : dataSnapshot.getChildren()) {
                        try {
                            Member member = memberSnapshot.getValue(Member.class);
                            if (member != null) {
                                android.util.Log.d("GroupDetailsActivity", "Loaded member: " + member.getName());
                                groupMembersList.add(member);
                                
                                // Convert Member to User for adapter compatibility
                                User user = new User();
                                user.setUid(member.getId());
                                user.setDisplayName(member.getName());
                                user.setUsername(member.getName());
                                user.setEmail(member.getMobile()); // Use mobile as email placeholder
                                
                                membersList.add(user);
                            }
                        } catch (Exception e) {
                            android.util.Log.e("GroupDetailsActivity", "Error parsing member data", e);
                        }
                    }
                }
                
                android.util.Log.d("GroupDetailsActivity", "Total members loaded: " + membersList.size());
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    membersAdapter.notifyDataSetChanged();
                    updateMembersEmptyState();
                    
                    // Show success message
                    if (membersList.size() > 1) { // More than just admin
                        Toast.makeText(GroupDetailsActivity.this, 
                            "Loaded " + (membersList.size() - 1) + " members + Admin", 
                            Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                android.util.Log.e("GroupDetailsActivity", "Error loading members: " + databaseError.getMessage());
                runOnUiThread(() -> {
                    membersAdapter.notifyDataSetChanged();
                    updateMembersEmptyState();
                    Toast.makeText(GroupDetailsActivity.this, 
                        "Error loading members: " + databaseError.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
