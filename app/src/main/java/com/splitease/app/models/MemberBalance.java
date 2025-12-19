package com.splitease.app.models;

/**
 * MemberBalance model to track financial status of each member in a group
 * Shows how much money each member owes or is owed
 */
public class MemberBalance {
    private String memberId;
    private String memberName;
    private double balance; // Positive = owed money, Negative = owes money
    private double totalPaid; // Total amount this member has paid
    private double totalOwed; // Total amount this member owes
    private double netBalance; // Net balance (totalPaid - totalOwed)
    
    public MemberBalance() {
        // Default constructor for Firebase
    }
    
    public MemberBalance(String memberId, String memberName) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.balance = 0.0;
        this.totalPaid = 0.0;
        this.totalOwed = 0.0;
        this.netBalance = 0.0;
    }
    
    // Getters and Setters
    public String getMemberId() {
        return memberId;
    }
    
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }
    
    public String getMemberName() {
        return memberName;
    }
    
    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
    
    public double getBalance() {
        return balance;
    }
    
    public void setBalance(double balance) {
        this.balance = balance;
    }
    
    public double getTotalPaid() {
        return totalPaid;
    }
    
    public void setTotalPaid(double totalPaid) {
        this.totalPaid = totalPaid;
        calculateNetBalance();
    }
    
    public double getTotalOwed() {
        return totalOwed;
    }
    
    public void setTotalOwed(double totalOwed) {
        this.totalOwed = totalOwed;
        calculateNetBalance();
    }
    
    public double getNetBalance() {
        return netBalance;
    }
    
    public void setNetBalance(double netBalance) {
        this.netBalance = netBalance;
    }
    
    /**
     * Add amount to total paid by this member
     */
    public void addPayment(double amount) {
        this.totalPaid += amount;
        calculateNetBalance();
    }
    
    /**
     * Add amount to total owed by this member
     */
    public void addDebt(double amount) {
        this.totalOwed += amount;
        calculateNetBalance();
    }
    
    /**
     * Calculate net balance (positive = owed money, negative = owes money)
     */
    private void calculateNetBalance() {
        this.netBalance = totalPaid - totalOwed;
        this.balance = netBalance;
    }
    
    /**
     * Get formatted balance message
     */
    public String getBalanceMessage() {
        if (netBalance > 0) {
            return String.format("Gets back ₹%.2f", Math.abs(netBalance));
        } else if (netBalance < 0) {
            return String.format("Owes ₹%.2f", Math.abs(netBalance));
        } else {
            return "Settled up";
        }
    }
    
    /**
     * Get balance status (positive, negative, or settled)
     */
    public String getBalanceStatus() {
        if (netBalance > 0) {
            return "POSITIVE"; // Gets money back
        } else if (netBalance < 0) {
            return "NEGATIVE"; // Owes money
        } else {
            return "SETTLED"; // All settled
        }
    }
    
    /**
     * Check if this member has a positive balance (gets money back)
     */
    public boolean hasPositiveBalance() {
        return netBalance > 0;
    }
    
    /**
     * Check if this member has a negative balance (owes money)
     */
    public boolean hasNegativeBalance() {
        return netBalance < 0;
    }
    
    /**
     * Check if this member is settled up
     */
    public boolean isSettled() {
        return Math.abs(netBalance) < 0.01; // Consider amounts less than 1 paisa as settled
    }
}
