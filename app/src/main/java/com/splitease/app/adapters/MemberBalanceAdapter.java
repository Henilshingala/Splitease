package com.splitease.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.splitease.app.R;
import com.splitease.app.models.MemberBalance;

import java.util.List;

/**
 * Adapter to display member balances in the expense page
 * Shows who owes money and who should receive money
 */
public class MemberBalanceAdapter extends RecyclerView.Adapter<MemberBalanceAdapter.BalanceViewHolder> {
    
    private List<MemberBalance> balances;
    private Context context;
    
    public MemberBalanceAdapter(List<MemberBalance> balances, Context context) {
        this.balances = balances;
        this.context = context;
    }
    
    @NonNull
    @Override
    public BalanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member_balance, parent, false);
        return new BalanceViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull BalanceViewHolder holder, int position) {
        MemberBalance balance = balances.get(position);
        
        // Set member name
        holder.tvMemberName.setText(balance.getMemberName());
        
        // Set member initial
        String initial = balance.getMemberName().substring(0, 1).toUpperCase();
        holder.tvMemberInitial.setText(initial);
        
        // Set balance message and color based on status
        holder.tvBalanceMessage.setText(balance.getBalanceMessage());
        
        // Set colors based on balance status
        if (balance.hasPositiveBalance()) {
            // Green for positive balance (gets money back)
            holder.tvBalanceMessage.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            holder.tvBalanceAmount.setTextColor(ContextCompat.getColor(context, android.R.color.holo_green_dark));
            holder.tvBalanceAmount.setText(String.format("+₹%.2f", Math.abs(balance.getNetBalance())));
        } else if (balance.hasNegativeBalance()) {
            // Red for negative balance (owes money)
            holder.tvBalanceMessage.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
            holder.tvBalanceAmount.setTextColor(ContextCompat.getColor(context, android.R.color.holo_red_dark));
            holder.tvBalanceAmount.setText(String.format("-₹%.2f", Math.abs(balance.getNetBalance())));
        } else {
            // Gray for settled
            holder.tvBalanceMessage.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            holder.tvBalanceAmount.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            holder.tvBalanceAmount.setText("₹0.00");
        }
        
        // Set detailed information
        holder.tvTotalPaid.setText(String.format("Paid: ₹%.2f", balance.getTotalPaid()));
        holder.tvTotalOwed.setText(String.format("Share: ₹%.2f", balance.getTotalOwed()));
        
        // Set background color based on balance status
        if (balance.hasPositiveBalance()) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_green_light));
        } else if (balance.hasNegativeBalance()) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.holo_red_light));
        } else {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.white));
        }
        
        // Set alpha for subtle background effect
        holder.itemView.getBackground().setAlpha(30);
    }
    
    @Override
    public int getItemCount() {
        return balances != null ? balances.size() : 0;
    }
    
    /**
     * Update the balance list
     */
    public void updateBalances(List<MemberBalance> newBalances) {
        this.balances = newBalances;
        notifyDataSetChanged();
    }
    
    static class BalanceViewHolder extends RecyclerView.ViewHolder {
        TextView tvMemberName;
        TextView tvMemberInitial;
        TextView tvBalanceMessage;
        TextView tvBalanceAmount;
        TextView tvTotalPaid;
        TextView tvTotalOwed;
        
        public BalanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMemberName = itemView.findViewById(R.id.tv_member_name);
            tvMemberInitial = itemView.findViewById(R.id.tv_member_initial);
            tvBalanceMessage = itemView.findViewById(R.id.tv_balance_message);
            tvBalanceAmount = itemView.findViewById(R.id.tv_balance_amount);
            tvTotalPaid = itemView.findViewById(R.id.tv_total_paid);
            tvTotalOwed = itemView.findViewById(R.id.tv_total_owed);
        }
    }
}
