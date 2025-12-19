package com.splitease.app.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.splitease.app.R;
import com.splitease.app.databinding.ItemExpenseBinding;
import com.splitease.app.models.Expense;
import com.splitease.app.models.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adapter for displaying expenses in RecyclerView
 */
public class ExpensesAdapter extends RecyclerView.Adapter<ExpensesAdapter.ExpenseViewHolder> {

    private List<Expense> expenses;
    private Map<String, User> usersMap;
    private String currentUserId;
    private OnExpenseActionListener listener;

    public interface OnExpenseActionListener {
        void onSettleExpense(Expense expense);
    }

    public ExpensesAdapter(List<Expense> expenses, Map<String, User> usersMap, String currentUserId) {
        this.expenses = expenses;
        this.usersMap = usersMap;
        this.currentUserId = currentUserId;
    }

    public void setOnExpenseActionListener(OnExpenseActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemExpenseBinding binding = ItemExpenseBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ExpenseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private ItemExpenseBinding binding;

        public ExpenseViewHolder(ItemExpenseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Expense expense) {
            // Set expense name
            binding.tvExpenseName.setText(expense.getExpenseName());

            // Set total amount
            binding.tvTotalAmount.setText(String.format(Locale.getDefault(), "₹%.2f", expense.getAmount()));

            // Set paid by
            String paidByText;
            if (expense.getPaidByUsername() != null && !expense.getPaidByUsername().isEmpty()) {
                if (expense.getPaidBy().equals(currentUserId)) {
                    paidByText = "Paid by You";
                } else {
                    paidByText = "Paid by " + expense.getPaidByUsername();
                }
            } else {
                User paidByUser = usersMap.get(expense.getPaidBy());
                if (paidByUser != null) {
                    if (expense.getPaidBy().equals(currentUserId)) {
                        paidByText = "Paid by You";
                    } else {
                        String displayName = paidByUser.getDisplayName() != null ? paidByUser.getDisplayName() : paidByUser.getUsername();
                        paidByText = "Paid by " + displayName;
                    }
                } else {
                    paidByText = "Paid by Unknown";
                }
            }
            binding.tvPaidBy.setText(paidByText);

            // Set date
            String dateText = formatDate(expense.getTimestamp());
            binding.tvDate.setText(dateText);

            // Calculate and set your share
            setYourShare(expense);
            
            // Setup settle button
            setupSettleButton(expense);
        }

        private void setYourShare(Expense expense) {
            // Check if current user has settled this expense
            boolean isSettled = expense.getSettledBy() != null && 
                               expense.getSettledBy().contains(currentUserId);
            
            if (expense.getPaidBy().equals(currentUserId)) {
                // Current user paid - show how much others owe
                if (expense.getParticipants() != null && expense.getSplitPerPerson() > 0) {
                    double totalOwed = (expense.getParticipants().size() - 1) * expense.getSplitPerPerson();
                    binding.tvYourShare.setText(String.format(Locale.getDefault(), "Others owe you ₹%.2f", totalOwed));
                } else {
                    binding.tvYourShare.setText("You paid");
                }
                binding.tvYourShare.setTextColor(binding.getRoot().getContext()
                    .getColor(R.color.expense_positive));
            } else if (isSettled) {
                // Current user has settled
                binding.tvYourShare.setText("Settled");
                binding.tvYourShare.setTextColor(binding.getRoot().getContext()
                    .getColor(R.color.expense_neutral));
            } else {
                // Current user owes money
                double shareAmount;
                if (expense.getSplitPerPerson() > 0) {
                    shareAmount = expense.getSplitPerPerson();
                } else {
                    // Fallback calculation if split not calculated
                    int memberCount = expense.getParticipants() != null ? expense.getParticipants().size() : 2;
                    shareAmount = expense.getAmount() / memberCount;
                }
                
                // Get payer name for the message
                String payerName = "them";
                if (expense.getPaidByUsername() != null && !expense.getPaidByUsername().isEmpty()) {
                    payerName = expense.getPaidByUsername();
                } else {
                    User paidByUser = usersMap.get(expense.getPaidBy());
                    if (paidByUser != null) {
                        payerName = paidByUser.getDisplayName() != null ? paidByUser.getDisplayName() : paidByUser.getUsername();
                    }
                }
                
                binding.tvYourShare.setText(String.format(Locale.getDefault(), "You owe ₹%.2f to %s", shareAmount, payerName));
                binding.tvYourShare.setTextColor(binding.getRoot().getContext()
                    .getColor(R.color.expense_negative));
            }
        }

        private void setupSettleButton(Expense expense) {
            // Check if current user has settled this expense
            boolean isSettled = expense.getSettledBy() != null && 
                               expense.getSettledBy().contains(currentUserId);
            
            // Show settle button only if:
            // 1. Current user didn't pay
            // 2. Current user hasn't settled yet
            // 3. We have a listener to handle the action
            if (!expense.getPaidBy().equals(currentUserId) && !isSettled && listener != null) {
                binding.btnSettle.setVisibility(View.VISIBLE);
                binding.btnSettle.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onSettleExpense(expense);
                    }
                });
            } else {
                binding.btnSettle.setVisibility(View.GONE);
            }
        }

        private String formatDate(long timestamp) {
            Date date = new Date(timestamp);
            Date today = new Date();
            
            // Check if it's today
            SimpleDateFormat dayFormat = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
            if (dayFormat.format(date).equals(dayFormat.format(today))) {
                SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                return "Today, " + timeFormat.format(date);
            } else {
                // Check if it's yesterday
                Date yesterday = new Date(today.getTime() - 24 * 60 * 60 * 1000);
                if (dayFormat.format(date).equals(dayFormat.format(yesterday))) {
                    SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
                    return "Yesterday, " + timeFormat.format(date);
                } else {
                    // Show full date
                    SimpleDateFormat fullFormat = new SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault());
                    return fullFormat.format(date);
                }
            }
        }
    }
}
