package com.splitease.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.splitease.app.R;
import com.splitease.app.models.Member;

import java.util.List;

/**
 * Adapter for displaying simple member list
 */
public class MemberListAdapter extends RecyclerView.Adapter<MemberListAdapter.MemberViewHolder> {

    private List<Member> members;
    private OnMemberActionListener listener;

    public interface OnMemberActionListener {
        void onRemoveMember(Member member);
    }

    public MemberListAdapter(List<Member> members, OnMemberActionListener listener) {
        this.members = members;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_simple_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        if (members != null && position < members.size()) {
            Member member = members.get(position);
            holder.bind(member);
        }
    }

    @Override
    public int getItemCount() {
        return members != null ? members.size() : 0;
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName;
        private TextView tvMobile;
        private TextView tvInitials;
        private View btnRemove;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMemberName);
            tvMobile = itemView.findViewById(R.id.tvMemberMobile);
            tvInitials = itemView.findViewById(R.id.tvInitials);
            btnRemove = itemView.findViewById(R.id.btnRemoveMember);
        }

        public void bind(Member member) {
            if (member != null) {
                tvName.setText(member.getName() != null ? member.getName() : "Unknown");
                tvMobile.setText(member.getMobile() != null ? member.getMobile() : "No mobile");
                tvInitials.setText(member.getInitials());

                btnRemove.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onRemoveMember(member);
                    }
                });
            }
        }
    }
}
