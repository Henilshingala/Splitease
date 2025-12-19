package com.splitease.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.splitease.app.databinding.ItemMemberBinding;
import com.splitease.app.models.Group;
import com.splitease.app.models.User;

import java.util.List;

/**
 * Adapter for displaying group members in RecyclerView
 */
public class MembersAdapter extends RecyclerView.Adapter<MembersAdapter.MemberViewHolder> {

    private List<User> members;
    private Group group;

    public MembersAdapter(List<User> members, Group group) {
        this.members = members;
        this.group = group;
    }

    public void setGroup(Group group) {
        this.group = group;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMemberBinding binding = ItemMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MemberViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        android.util.Log.d("MembersAdapter", "Binding member at position: " + position);
        if (members != null && position < members.size()) {
            User member = members.get(position);
            if (member != null) {
                android.util.Log.d("MembersAdapter", "Binding member: " + member.getUsername());
                holder.bind(member);
            } else {
                android.util.Log.w("MembersAdapter", "Member is null at position: " + position);
            }
        } else {
            android.util.Log.w("MembersAdapter", "Invalid position or null members list");
        }
    }

    @Override
    public int getItemCount() {
        int count = members != null ? members.size() : 0;
        android.util.Log.d("MembersAdapter", "getItemCount: " + count);
        return count;
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private ItemMemberBinding binding;

        public MemberViewHolder(ItemMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User member) {
            android.util.Log.d("MembersAdapter", "Binding member: " + (member != null ? member.getUsername() : "null"));
            
            if (member != null) {
                // Set avatar with first letter of username
                String initials = member.getInitials();
                binding.tvAvatar.setText(initials != null ? initials : "?");
                android.util.Log.d("MembersAdapter", "Set avatar: " + initials);

                // Set username
                String username = member.getUsername() != null ? member.getUsername() : "Unknown User";
                binding.tvUsername.setText(username);
                android.util.Log.d("MembersAdapter", "Set username: " + username);

                // Set email
                String email = member.getEmail() != null ? member.getEmail() : "No email";
                binding.tvEmail.setText(email);
                android.util.Log.d("MembersAdapter", "Set email: " + email);

                // Show admin badge if this user is the group creator
                if (group != null && group.getCreatedBy() != null && 
                    group.getCreatedBy().equals(member.getUid())) {
                    binding.tvAdminBadge.setVisibility(View.VISIBLE);
                    android.util.Log.d("MembersAdapter", "Showing admin badge");
                } else {
                    binding.tvAdminBadge.setVisibility(View.GONE);
                }
            } else {
                android.util.Log.w("MembersAdapter", "Member is null, setting default values");
                binding.tvAvatar.setText("?");
                binding.tvUsername.setText("Unknown");
                binding.tvEmail.setText("No email");
                binding.tvAdminBadge.setVisibility(View.GONE);
            }
        }
    }
}
