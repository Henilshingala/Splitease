package com.splitease.app.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import androidx.annotation.NonNull;

import android.view.Menu;
import android.view.MenuItem;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.splitease.app.R;
import com.splitease.app.databinding.ActivityAddExpenseBinding;
import com.splitease.app.models.Expense;
import com.splitease.app.models.Group;
import com.splitease.app.models.Member;
import com.splitease.app.models.User;
import com.splitease.app.utils.ValidationUtils;
import com.splitease.app.utils.DatabaseUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AddExpenseActivity - Allows users to add new expenses to a group
 */
public class AddExpenseActivity extends AppCompatActivity {

    private ActivityAddExpenseBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference database;
    private FirebaseUser currentUser;
    private String userEmail;
    
    private String groupId;
    private String groupName;
    private Group currentGroup;
    private List<Member> groupMembers;
    private Map<String, Member> membersMap;
    private String selectedPayerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        android.util.Log.d("AddExpenseActivity", "onCreate called");
        
        binding = ActivityAddExpenseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance().getReference();
        currentUser = mAuth.getCurrentUser();
        
        if (currentUser == null) {
            android.util.Log.e("AddExpenseActivity", "User not authenticated");
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        userEmail = currentUser.getEmail();
        android.util.Log.d("AddExpenseActivity", "User email: " + userEmail);

        // Initialize data
        groupMembers = new ArrayList<>();
        membersMap = new HashMap<>();
        
        // Get data from intent
        getIntentData();
        android.util.Log.d("AddExpenseActivity", "Group ID: " + groupId + ", Group Name: " + groupName);
        
        setupToolbar();
        setupClickListeners();
        
        // Add test button to manually trigger dropdown (for debugging)
        binding.actvWhoPaid.setOnLongClickListener(v -> {
            android.util.Log.d("AddExpenseActivity", "Long click - forcing dropdown display");
            android.util.Log.d("AddExpenseActivity", "Members count: " + groupMembers.size());
            for (int i = 0; i < groupMembers.size(); i++) {
                android.util.Log.d("AddExpenseActivity", "Member " + i + ": " + groupMembers.get(i).getName());
            }
            binding.actvWhoPaid.showDropDown();
            return true;
        });
        
        loadGroupMembers();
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

    private void setupClickListeners() {
        binding.btnAddExpense.setOnClickListener(v -> {
            if (validateInputs()) {
                addExpense();
            }
        });
        
        // Delete group button click listener
        binding.btnDeleteGroup.setOnClickListener(v -> {
            android.util.Log.d("AddExpenseActivity", "Delete group button clicked");
            showDeleteGroupDialog();
        });
        
        // Setup dropdown click listener
        binding.actvWhoPaid.setOnItemClickListener((parent, view, position, id) -> {
            android.util.Log.d("AddExpenseActivity", "Dropdown item clicked at position: " + position);
            if (position < groupMembers.size()) {
                Member selectedMember = groupMembers.get(position);
                selectedPayerId = selectedMember.getId();
                android.util.Log.d("AddExpenseActivity", "Selected payer: " + selectedMember.getName());
                updateSplitInfo();
            }
        });
        
        // Also setup click listener for the dropdown itself
        binding.actvWhoPaid.setOnClickListener(v -> {
            android.util.Log.d("AddExpenseActivity", "Dropdown clicked, showing options");
            android.util.Log.d("AddExpenseActivity", "Current adapter item count: " + 
                (binding.actvWhoPaid.getAdapter() != null ? binding.actvWhoPaid.getAdapter().getCount() : "null"));
            binding.actvWhoPaid.showDropDown();
        });
        
        // Add focus listener to show dropdown when focused
        binding.actvWhoPaid.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                android.util.Log.d("AddExpenseActivity", "Dropdown focused, showing dropdown");
                binding.actvWhoPaid.showDropDown();
            }
        });
    }


    /**
     * Load group members from the user-specific database path
     * Members are stored under: users/{encodedEmail}/groups/{groupId}/members/{memberId}
     */
    private void loadGroupMembers() {
        if (groupId == null || groupId.isEmpty()) {
            android.util.Log.e("AddExpenseActivity", "Invalid group ID");
            Toast.makeText(this, "Invalid group ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        if (userEmail == null || userEmail.isEmpty()) {
            android.util.Log.e("AddExpenseActivity", "User email is null");
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        android.util.Log.d("AddExpenseActivity", "Loading members for user: " + userEmail + ", group: " + groupId);
        
        // Create database path: users/{encodedEmail}/groups/{groupId}/members
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        
        if (encodedEmail == null) {
            android.util.Log.e("AddExpenseActivity", "Failed to encode user email");
            finish();
            return;
        }
        DatabaseReference membersRef = database.child("users").child(encodedEmail).child("groups").child(groupId).child("members");
        
        membersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                android.util.Log.d("AddExpenseActivity", "Members data exists: " + dataSnapshot.exists());
                android.util.Log.d("AddExpenseActivity", "Members count: " + dataSnapshot.getChildrenCount());
                
                groupMembers.clear();
                membersMap.clear();
                
                // First, add the current user (admin) to the members list
                Member adminMember = new Member();
                adminMember.setId(currentUser.getUid());
                adminMember.setName(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Admin (You)");
                adminMember.setMobile(userEmail); // Use email as placeholder
                
                groupMembers.add(adminMember);
                membersMap.put(adminMember.getId(), adminMember);
                android.util.Log.d("AddExpenseActivity", "Added admin member: " + adminMember.getName());
                
                // Then load regular members from database
                if (dataSnapshot.exists() && dataSnapshot.getChildrenCount() > 0) {
                    for (DataSnapshot memberSnapshot : dataSnapshot.getChildren()) {
                        try {
                            Member member = memberSnapshot.getValue(Member.class);
                            if (member != null) {
                                android.util.Log.d("AddExpenseActivity", "Loaded member: " + member.getName() + " - " + member.getMobile());
                                groupMembers.add(member);
                                membersMap.put(member.getId(), member);
                            }
                        } catch (Exception e) {
                            android.util.Log.e("AddExpenseActivity", "Error parsing member data", e);
                        }
                    }
                } else {
                    android.util.Log.d("AddExpenseActivity", "No regular members found, only admin available");
                }
                
                android.util.Log.d("AddExpenseActivity", "Final members list size: " + groupMembers.size());
                
                if (groupMembers.isEmpty()) {
                    android.util.Log.w("AddExpenseActivity", "No valid members found after parsing");
                    Toast.makeText(AddExpenseActivity.this, "No valid members found. Please add members first.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    android.util.Log.d("AddExpenseActivity", "Setting up dropdown with " + groupMembers.size() + " members");
                    setupMemberDropdown();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                android.util.Log.e("AddExpenseActivity", "Error loading members: " + databaseError.getMessage());
                Toast.makeText(AddExpenseActivity.this, "Error loading members: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void setupMemberDropdown() {
        android.util.Log.d("AddExpenseActivity", "Setting up member dropdown with " + groupMembers.size() + " members");
        
        List<String> memberNames = new ArrayList<>();
        for (Member member : groupMembers) {
            String displayName = member.getName();
            memberNames.add(displayName);
            android.util.Log.d("AddExpenseActivity", "Added member to dropdown: " + displayName);
        }
        
        if (memberNames.isEmpty()) {
            android.util.Log.w("AddExpenseActivity", "No member names to show in dropdown");
            Toast.makeText(this, "No members found for dropdown", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create adapter with better layout for dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_dropdown_item_1line, memberNames);
        
        // Set the adapter
        binding.actvWhoPaid.setAdapter(adapter);
        
        // Configure dropdown behavior
        binding.actvWhoPaid.setThreshold(0); // Show dropdown immediately
        binding.actvWhoPaid.setDropDownHeight(400); // Set dropdown height
        
        android.util.Log.d("AddExpenseActivity", "Dropdown adapter set with " + memberNames.size() + " items");
        
        // Set admin (first member) as default
        if (!groupMembers.isEmpty()) {
            binding.actvWhoPaid.setText(memberNames.get(0), false);
            selectedPayerId = groupMembers.get(0).getId();
            android.util.Log.d("AddExpenseActivity", "Set default payer (admin): " + memberNames.get(0));
        }
        
        // Force dropdown to show all items
        runOnUiThread(() -> {
            binding.actvWhoPaid.post(() -> {
                android.util.Log.d("AddExpenseActivity", "Dropdown setup completed on UI thread");
                updateSplitInfo();
            });
        });
    }

    private void updateSplitInfo() {
        if (!groupMembers.isEmpty() && selectedPayerId != null) {
            int memberCount = groupMembers.size();
            String payerName = "";
            
            Member payer = membersMap.get(selectedPayerId);
            if (payer != null) {
                payerName = payer.getName();
            }
            
            // Create a detailed split message showing who owes whom
            StringBuilder splitInfo = new StringBuilder();
            splitInfo.append(String.format("This expense will be split equally among %d members.\n", memberCount));
            splitInfo.append(String.format("%s will be marked as the person who paid.\n\n", payerName));
            
            // Show who will owe money to the payer
            splitInfo.append("After adding expense:\n");
            for (Member member : groupMembers) {
                if (!member.getId().equals(selectedPayerId)) {
                    splitInfo.append(String.format("• %s will owe money to %s\n", member.getName(), payerName));
                }
            }
            
            binding.tvSplitInfo.setText(splitInfo.toString());
        }
    }

    private boolean validateInputs() {
        String expenseName = binding.etExpenseName.getText().toString().trim();
        String amountStr = binding.etAmount.getText().toString().trim();

        // Reset errors
        binding.tilExpenseName.setError(null);
        binding.tilAmount.setError(null);
        binding.tilWhoPaid.setError(null);

        boolean isValid = true;

        // Validate expense name
        if (TextUtils.isEmpty(expenseName)) {
            binding.tilExpenseName.setError(getString(R.string.field_required));
            isValid = false;
        } else if (expenseName.length() < 3) {
            binding.tilExpenseName.setError("Expense name must be at least 3 characters");
            isValid = false;
        }

        // Validate amount
        if (TextUtils.isEmpty(amountStr)) {
            binding.tilAmount.setError(getString(R.string.field_required));
            isValid = false;
        } else if (!ValidationUtils.isValidAmount(amountStr)) {
            binding.tilAmount.setError(getString(R.string.invalid_amount));
            isValid = false;
        }

        // Validate who paid selection
        if (selectedPayerId == null || selectedPayerId.isEmpty()) {
            binding.tilWhoPaid.setError("Please select who paid");
            isValid = false;
        }

        return isValid;
    }

    private void addExpense() {
        String expenseName = binding.etExpenseName.getText().toString().trim();
        String amountStr = binding.etAmount.getText().toString().trim();
        double amount = Double.parseDouble(amountStr);

        showLoading(true);

        // Create expense object with selected payer
        Expense expense = new Expense(expenseName, amount, selectedPayerId, groupId);
        
        // Set payer username
        Member payer = membersMap.get(selectedPayerId);
        if (payer != null) {
            expense.setPaidByUsername(payer.getName());
        }
        
        // Set participants (all group member IDs)
        List<String> participantIds = new ArrayList<>();
        for (Member member : groupMembers) {
            participantIds.add(member.getId());
        }
        expense.setParticipants(participantIds);
        
        // Calculate split
        expense.calculateSplit();

        // Save to user-specific database path
        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        DatabaseReference expenseRef = DatabaseUtils.getGroupExpensesRef(encodedEmail, groupId);
        
        if (expenseRef == null) {
            android.util.Log.e("AddExpenseActivity", "Failed to get expense reference");
            showLoading(false);
            Toast.makeText(this, "Database error", Toast.LENGTH_SHORT).show();
            return;
        }
        String expenseId = expenseRef.push().getKey();
        
        if (expenseId != null) {
            expense.setId(expenseId);
            android.util.Log.d("AddExpenseActivity", "Saving expense: " + expenseName + " paid by " + expense.getPaidByUsername() + " split among " + expense.getParticipants().size() + " members");
            
            expenseRef.child(expenseId)
                    .setValue(expense)
                    .addOnSuccessListener(aVoid -> {
                        showLoading(false);
                        
                        // Show success message with split details
                        String successMessage = String.format("Expense '%s' added successfully!\n\nAmount: $%.2f\nPaid by: %s\nSplit among: %d members", 
                            expenseName, amount, expense.getPaidByUsername(), groupMembers.size());
                        
                        Toast.makeText(this, successMessage, Toast.LENGTH_LONG).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        android.util.Log.e("AddExpenseActivity", "Failed to add expense", e);
                        showLoading(false);
                        Toast.makeText(this, "Failed to add expense: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    });
        }
    }


    private void showLoading(boolean show) {
        if (show) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.btnAddExpense.setEnabled(false);
        } else {
            binding.progressBar.setVisibility(View.GONE);
            binding.btnAddExpense.setEnabled(true);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_expense, menu);
        android.util.Log.d("AddExpenseActivity", "Options menu created with " + menu.size() + " items");
        
        // Log each menu item for debugging
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            android.util.Log.d("AddExpenseActivity", "Menu item " + i + ": " + item.getTitle() + " (ID: " + item.getItemId() + ")");
        }
        
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        android.util.Log.d("AddExpenseActivity", "Menu item selected: " + item.getTitle() + " (ID: " + item.getItemId() + ")");
        
        if (item.getItemId() == R.id.action_delete_group) {
            android.util.Log.d("AddExpenseActivity", "Delete group menu item clicked");
            showDeleteGroupDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Show dialog to confirm group deletion
     */
    private void showDeleteGroupDialog() {
        android.util.Log.d("AddExpenseActivity", "Showing delete group dialog");
        
        String groupDisplayName = (groupName != null && !groupName.isEmpty()) ? groupName : "this group";
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Group")
                .setMessage("Are you sure you want to delete '" + groupDisplayName + "'?\n\nThis will permanently delete:\n• All group members\n• All expenses\n• All group data\n\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    android.util.Log.d("AddExpenseActivity", "User confirmed group deletion");
                    deleteGroup();
                })
                .setNegativeButton("Cancel", (dialog, which) -> {
                    android.util.Log.d("AddExpenseActivity", "User cancelled group deletion");
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setCancelable(true)
                .show();
    }

    /**
     * Delete the group and all associated data
     */
    private void deleteGroup() {
        if (userEmail == null || groupId == null) {
            android.util.Log.e("AddExpenseActivity", "Cannot delete group - userEmail: " + userEmail + ", groupId: " + groupId);
            Toast.makeText(this, "Cannot delete group: missing data", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        android.util.Log.d("AddExpenseActivity", "Starting group deletion process for group: " + groupId);
        android.util.Log.d("AddExpenseActivity", "User email: " + userEmail);

        String encodedEmail = DatabaseUtils.encodeEmailForFirebase(userEmail);
        android.util.Log.d("AddExpenseActivity", "Encoded email: " + encodedEmail);
        
        DatabaseReference groupRef = database.child("users").child(encodedEmail).child("groups").child(groupId);
        android.util.Log.d("AddExpenseActivity", "Database path: users/" + encodedEmail + "/groups/" + groupId);

        // First check if the group exists
        groupRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                android.util.Log.d("AddExpenseActivity", "Group exists in database: " + dataSnapshot.exists());
                
                if (dataSnapshot.exists()) {
                    // Group exists, proceed with deletion
                    groupRef.removeValue()
                            .addOnSuccessListener(aVoid -> {
                                android.util.Log.d("AddExpenseActivity", "Group deleted successfully from database");
                                showLoading(false);
                                
                                // Show success message
                                Toast.makeText(AddExpenseActivity.this, 
                                    "Group '" + (groupName != null ? groupName : "Unknown") + "' deleted successfully!", 
                                    Toast.LENGTH_LONG).show();
                                
                                // Close this activity and return to MainActivity
                                android.util.Log.d("AddExpenseActivity", "Finishing activity and returning to main screen");
                                
                                // Set result to indicate group was deleted
                                setResult(RESULT_OK);
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                android.util.Log.e("AddExpenseActivity", "Failed to delete group from database", e);
                                showLoading(false);
                                Toast.makeText(AddExpenseActivity.this, 
                                    "Failed to delete group: " + e.getMessage(), 
                                    Toast.LENGTH_LONG).show();
                            });
                } else {
                    // Group doesn't exist
                    android.util.Log.w("AddExpenseActivity", "Group not found in database, may have been already deleted");
                    showLoading(false);
                    Toast.makeText(AddExpenseActivity.this, 
                        "Group not found. It may have been already deleted.", 
                        Toast.LENGTH_LONG).show();
                    
                    // Still finish the activity since the group doesn't exist
                    setResult(RESULT_OK);
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                android.util.Log.e("AddExpenseActivity", "Database error while checking group existence", databaseError.toException());
                showLoading(false);
                Toast.makeText(AddExpenseActivity.this, 
                    "Database error: " + databaseError.getMessage(), 
                    Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
        