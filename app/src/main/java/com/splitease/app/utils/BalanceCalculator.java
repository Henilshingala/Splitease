package com.splitease.app.utils;

import android.util.Log;
import com.splitease.app.models.Expense;
import com.splitease.app.models.Member;
import com.splitease.app.models.MemberBalance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class to calculate member balances from expenses
 * Determines who owes money and who should receive money
 */
public class BalanceCalculator {
    
    private static final String TAG = "BalanceCalculator";
    
    /**
     * Calculate balances for all members based on expenses
     * @param members List of all group members
     * @param expenses List of all group expenses
     * @return List of MemberBalance objects showing financial status
     */
    public static List<MemberBalance> calculateMemberBalances(List<Member> members, List<Expense> expenses) {
        Log.d(TAG, "Calculating balances for " + members.size() + " members and " + expenses.size() + " expenses");
        
        Map<String, MemberBalance> balanceMap = new HashMap<>();
        
        // Initialize balances for all members
        for (Member member : members) {
            MemberBalance balance = new MemberBalance(member.getId(), member.getName());
            balanceMap.put(member.getId(), balance);
        }
        
        // Process each expense
        for (Expense expense : expenses) {
            processExpense(expense, balanceMap);
        }
        
        // Convert map to list and log results
        List<MemberBalance> balances = new ArrayList<>(balanceMap.values());
        
        for (MemberBalance balance : balances) {
            Log.d(TAG, String.format("Member: %s, Paid: ₹%.2f, Owes: ₹%.2f, Net: ₹%.2f (%s)", 
                balance.getMemberName(), 
                balance.getTotalPaid(), 
                balance.getTotalOwed(), 
                balance.getNetBalance(),
                balance.getBalanceStatus()));
        }
        
        return balances;
    }
    
    /**
     * Process a single expense and update member balances
     */
    private static void processExpense(Expense expense, Map<String, MemberBalance> balanceMap) {
        if (expense.getParticipants() == null || expense.getParticipants().isEmpty()) {
            Log.w(TAG, "Expense " + expense.getExpenseName() + " has no participants");
            return;
        }
        
        String payerId = expense.getPaidBy();
        double totalAmount = expense.getAmount();
        int participantCount = expense.getParticipants().size();
        double splitAmount = totalAmount / participantCount;
        
        Log.d(TAG, String.format("Processing expense: %s, Amount: ₹%.2f, Split: ₹%.2f per person", 
            expense.getExpenseName(), totalAmount, splitAmount));
        
        // Add payment to the person who paid
        MemberBalance payerBalance = balanceMap.get(payerId);
        if (payerBalance != null) {
            payerBalance.addPayment(totalAmount);
            Log.d(TAG, payerBalance.getMemberName() + " paid ₹" + totalAmount);
        }
        
        // Add debt to all participants (including the payer)
        for (String participantId : expense.getParticipants()) {
            MemberBalance participantBalance = balanceMap.get(participantId);
            if (participantBalance != null) {
                participantBalance.addDebt(splitAmount);
                Log.d(TAG, participantBalance.getMemberName() + " owes ₹" + splitAmount);
            }
        }
    }
    
    /**
     * Get detailed settlement suggestions - who should pay whom with optimized transactions
     * @param balances List of member balances
     * @return List of detailed settlement suggestions
     */
    public static List<String> getSettlementSuggestions(List<MemberBalance> balances) {
        List<String> suggestions = new ArrayList<>();
        
        // Create working copies to avoid modifying original balances
        List<MemberBalance> workingBalances = new ArrayList<>();
        for (MemberBalance balance : balances) {
            if (!balance.isSettled()) {
                MemberBalance copy = new MemberBalance(balance.getMemberId(), balance.getMemberName());
                copy.setNetBalance(balance.getNetBalance());
                workingBalances.add(copy);
            }
        }
        
        // Sort debtors (negative balance) and creditors (positive balance)
        List<MemberBalance> debtors = new ArrayList<>();
        List<MemberBalance> creditors = new ArrayList<>();
        
        for (MemberBalance balance : workingBalances) {
            if (balance.hasNegativeBalance()) {
                debtors.add(balance);
            } else if (balance.hasPositiveBalance()) {
                creditors.add(balance);
            }
        }
        
        // Sort by amount for optimal settlement
        debtors.sort((a, b) -> Double.compare(Math.abs(b.getNetBalance()), Math.abs(a.getNetBalance())));
        creditors.sort((a, b) -> Double.compare(b.getNetBalance(), a.getNetBalance()));
        
        // Generate optimized settlement suggestions
        int debtorIndex = 0;
        int creditorIndex = 0;
        
        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            MemberBalance debtor = debtors.get(debtorIndex);
            MemberBalance creditor = creditors.get(creditorIndex);
            
            double debtAmount = Math.abs(debtor.getNetBalance());
            double creditAmount = creditor.getNetBalance();
            
            if (debtAmount < 0.01 || creditAmount < 0.01) {
                if (debtAmount < 0.01) debtorIndex++;
                if (creditAmount < 0.01) creditorIndex++;
                continue;
            }
            
            double settlementAmount = Math.min(debtAmount, creditAmount);
            
            // Add settlement suggestion
            suggestions.add(String.format("%s should pay ₹%.2f to %s", 
                debtor.getMemberName(), settlementAmount, creditor.getMemberName()));
            
            // Update balances
            debtor.setNetBalance(debtor.getNetBalance() + settlementAmount);
            creditor.setNetBalance(creditor.getNetBalance() - settlementAmount);
            
            // Move to next if settled
            if (Math.abs(debtor.getNetBalance()) < 0.01) {
                debtorIndex++;
            }
            if (creditor.getNetBalance() < 0.01) {
                creditorIndex++;
            }
        }
        
        return suggestions;
    }
    
    /**
     * Get all member-to-member payment details including admin
     * @param balances List of member balances
     * @return List of all payment relationships
     */
    public static List<String> getAllPaymentDetails(List<MemberBalance> balances) {
        List<String> paymentDetails = new ArrayList<>();
        
        for (MemberBalance balance : balances) {
            String memberName = balance.getMemberName();
            double netBalance = balance.getNetBalance();
            
            if (balance.hasPositiveBalance()) {
                // This member should receive money
                paymentDetails.add(String.format("💰 %s will receive ₹%.2f total", 
                    memberName, Math.abs(netBalance)));
            } else if (balance.hasNegativeBalance()) {
                // This member owes money
                paymentDetails.add(String.format("💸 %s needs to pay ₹%.2f total", 
                    memberName, Math.abs(netBalance)));
            } else {
                // This member is settled
                paymentDetails.add(String.format("✅ %s is all settled up", memberName));
            }
        }
        
        return paymentDetails;
    }
    
    /**
     * Get detailed breakdown of who paid what and who owes what
     * @param balances List of member balances
     * @return Formatted breakdown string
     */
    public static String getDetailedBreakdown(List<MemberBalance> balances) {
        StringBuilder breakdown = new StringBuilder();
        
        breakdown.append("💳 PAYMENT BREAKDOWN:\n\n");
        
        for (MemberBalance balance : balances) {
            breakdown.append(String.format("👤 %s:\n", balance.getMemberName()));
            breakdown.append(String.format("   • Paid: ₹%.2f\n", balance.getTotalPaid()));
            breakdown.append(String.format("   • Share: ₹%.2f\n", balance.getTotalOwed()));
            
            if (balance.hasPositiveBalance()) {
                breakdown.append(String.format("   • Gets back: ₹%.2f ✅\n\n", Math.abs(balance.getNetBalance())));
            } else if (balance.hasNegativeBalance()) {
                breakdown.append(String.format("   • Still owes: ₹%.2f ❌\n\n", Math.abs(balance.getNetBalance())));
            } else {
                breakdown.append("   • Status: Settled ✅\n\n");
            }
        }
        
        return breakdown.toString();
    }
    
    /**
     * Get summary of group financial status
     */
    public static String getGroupSummary(List<MemberBalance> balances) {
        double totalPaid = 0;
        double totalOwed = 0;
        int settledMembers = 0;
        
        for (MemberBalance balance : balances) {
            totalPaid += balance.getTotalPaid();
            totalOwed += balance.getTotalOwed();
            if (balance.isSettled()) {
                settledMembers++;
            }
        }
        
        return String.format("Total Expenses: ₹%.2f | Settled Members: %d/%d", 
            totalPaid, settledMembers, balances.size());
    }
}
