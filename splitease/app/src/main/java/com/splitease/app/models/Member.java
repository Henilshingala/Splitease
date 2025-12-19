package com.splitease.app.models;

/**
 * Simple Member model for manual member addition
 */
public class Member {
    private String name;
    private String mobile;
    private String id;

    public Member() {
        // Default constructor required for Firebase
    }

    public Member(String name, String mobile) {
        this.name = name;
        this.mobile = mobile;
        this.id = generateId();
    }

    public Member(String id, String name, String mobile) {
        this.id = id;
        this.name = name;
        this.mobile = mobile;
    }

    private String generateId() {
        return "member_" + System.currentTimeMillis();
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInitials() {
        if (name != null && !name.trim().isEmpty()) {
            String[] parts = name.trim().split("\\s+");
            if (parts.length >= 2 && parts[0].length() > 0 && parts[1].length() > 0) {
                return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
            } else if (parts.length > 0 && parts[0].length() > 0) {
                return name.trim().substring(0, Math.min(2, name.trim().length())).toUpperCase();
            }
        }
        return "?";
    }

    @Override
    public String toString() {
        return name + " (" + mobile + ")";
    }
}
