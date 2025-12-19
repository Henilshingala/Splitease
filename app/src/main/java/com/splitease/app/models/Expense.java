package com.splitease.app.models;

import java.util.List;
import java.util.Map;

/**
 * Expense model class representing an expense in Firestore
 */
public class Expense {
    private String id;
    private String expenseName;
    private double amount;
    private String paidBy;
    private String paidByUsername;
    private long timestamp;
    private List<String> settledBy;
    private String groupId;
    private List<String> participants; // Members involved in this expense
    private Map<String, Double> splitAmounts; // How much each member owes
    private double splitPerPerson; // Amount each person should pay

    public Expense() {
        // Default constructor required for Firestore
    }

    public Expense(String expenseName, double amount, String paidBy, String groupId) {
        this.expenseName = expenseName;
        this.amount = amount;
        this.paidBy = paidBy;
        this.groupId = groupId;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getExpenseName() {
        return expenseName;
    }

    public void setExpenseName(String expenseName) {
        this.expenseName = expenseName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(String paidBy) {
        this.paidBy = paidBy;
    }

    public String getPaidByUsername() {
        return paidByUsername;
    }

    public void setPaidByUsername(String paidByUsername) {
        this.paidByUsername = paidByUsername;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public List<String> getSettledBy() {
        return settledBy;
    }

    public void setSettledBy(List<String> settledBy) {
        this.settledBy = settledBy;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public List<String> getParticipants() {
        return participants;
    }

    public void setParticipants(List<String> participants) {
        this.participants = participants;
    }

    public Map<String, Double> getSplitAmounts() {
        return splitAmounts;
    }

    public void setSplitAmounts(Map<String, Double> splitAmounts) {
        this.splitAmounts = splitAmounts;
    }

    public double getSplitPerPerson() {
        return splitPerPerson;
    }

    public void setSplitPerPerson(double splitPerPerson) {
        this.splitPerPerson = splitPerPerson;
    }

    /**
     * Calculate split amount per person based on number of participants
     */
    public void calculateSplit() {
        if (participants != null && !participants.isEmpty()) {
            this.splitPerPerson = amount / participants.size();
        }
    }

    /**
     * Get formatted split message for a specific user
     */
    public String getSplitMessageForUser(String userId, String userName, String paidByName) {
        if (paidBy.equals(userId)) {
            // This user paid, so they should receive money
            double totalOwed = (participants.size() - 1) * splitPerPerson;
            return String.format("You paid ₹%.2f. Others owe you ₹%.2f", amount, totalOwed);
        } else {
            // This user owes money to the person who paid
            return String.format("You owe ₹%.2f to %s", splitPerPerson, paidByName);
        }
    }
}
