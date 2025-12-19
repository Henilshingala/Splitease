package com.splitease.app.models;

import java.util.List;

/**
 * Group model class representing a group in Firestore
 */
public class Group {
    private String id;
    private String groupName;
    private List<String> members;
    private String createdBy;
    private long createdAt;
    private long lastActivity;

    public Group() {
        // Default constructor required for Firestore
    }

    public Group(String groupName, List<String> members, String createdBy) {
        this.groupName = groupName;
        this.members = members;
        this.createdBy = createdBy;
        this.createdAt = System.currentTimeMillis();
        this.lastActivity = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(long lastActivity) {
        this.lastActivity = lastActivity;
    }

    public int getMemberCount() {
        return members != null ? members.size() : 0;
    }
}
