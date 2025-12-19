package com.splitease.app.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.splitease.app.R;
import com.splitease.app.databinding.ItemGroupBinding;
import com.splitease.app.models.Group;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying groups in RecyclerView
 */
public class GroupsAdapter extends RecyclerView.Adapter<GroupsAdapter.GroupViewHolder> {

    private List<Group> groups;
    private OnGroupClickListener listener;

    public interface OnGroupClickListener {
        void onGroupClick(Group group);
    }

    public GroupsAdapter(List<Group> groups, OnGroupClickListener listener) {
        this.groups = groups;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGroupBinding binding = ItemGroupBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new GroupViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        Group group = groups.get(position);
        holder.bind(group);
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    class GroupViewHolder extends RecyclerView.ViewHolder {
        private ItemGroupBinding binding;

        public GroupViewHolder(ItemGroupBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            // Set click listener
            binding.getRoot().setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onGroupClick(groups.get(position));
                }
            });
        }

        public void bind(Group group) {
            binding.tvGroupName.setText(group.getGroupName());
            
            // Set member count
            String memberCountText = binding.getRoot().getContext()
                    .getString(R.string.total_members, group.getMemberCount());
            binding.tvMemberCount.setText(memberCountText);

            // Set last activity
            String lastActivityText = getLastActivityText(group.getLastActivity());
            binding.tvLastActivity.setText(lastActivityText);
        }

        private String getLastActivityText(long timestamp) {
            long currentTime = System.currentTimeMillis();
            long timeDiff = currentTime - timestamp;

            // Convert to days
            long days = timeDiff / (24 * 60 * 60 * 1000);

            if (days == 0) {
                return "Active today";
            } else if (days == 1) {
                return "Last activity: 1 day ago";
            } else if (days < 7) {
                return "Last activity: " + days + " days ago";
            } else if (days < 30) {
                long weeks = days / 7;
                return "Last activity: " + weeks + " week" + (weeks > 1 ? "s" : "") + " ago";
            } else {
                // Show actual date for older activities
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                return "Last activity: " + sdf.format(new Date(timestamp));
            }
        }
    }
}
