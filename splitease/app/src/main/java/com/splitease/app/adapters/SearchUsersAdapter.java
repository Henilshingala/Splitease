package com.splitease.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.splitease.app.databinding.ItemSearchUserBinding;
import com.splitease.app.models.User;

import java.util.List;

/**
 * Adapter for displaying search results of users
 */
public class SearchUsersAdapter extends RecyclerView.Adapter<SearchUsersAdapter.SearchUserViewHolder> {

    private List<User> users;
    private List<String> groupMembers;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onAddUser(User user);
    }

    public SearchUsersAdapter(List<User> users, OnUserActionListener listener) {
        this.users = users;
        this.listener = listener;
    }

    public void setGroupMembers(List<String> groupMembers) {
        this.groupMembers = groupMembers;
    }

    @NonNull
    @Override
    public SearchUserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSearchUserBinding binding = ItemSearchUserBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new SearchUserViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchUserViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    class SearchUserViewHolder extends RecyclerView.ViewHolder {
        private ItemSearchUserBinding binding;

        public SearchUserViewHolder(ItemSearchUserBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(User user) {
            // Set avatar with first letter of username
            binding.tvAvatar.setText(user.getInitials());

            // Set username
            binding.tvUsername.setText(user.getUsername());

            // Set email
            binding.tvEmail.setText(user.getEmail());

            // Check if user is already a member
            boolean isAlreadyMember = groupMembers != null && groupMembers.contains(user.getUid());

            if (isAlreadyMember) {
                binding.btnAdd.setVisibility(View.GONE);
                binding.tvAlreadyMember.setVisibility(View.VISIBLE);
            } else {
                binding.btnAdd.setVisibility(View.VISIBLE);
                binding.tvAlreadyMember.setVisibility(View.GONE);

                // Set click listener for add button
                binding.btnAdd.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onAddUser(user);
                    }
                });
            }
        }
    }
}
