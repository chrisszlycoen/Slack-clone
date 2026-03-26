package com.slackclone.model;

import com.google.gson.annotations.Expose;

public class User {
    @Expose private String id;
    @Expose private String email;
    @Expose private String username;
    private String passwordHash;
    @Expose private String status;

    @Expose private String avatarUrl;
    @Expose private String displayName;

    public User() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; } 
    public void setUsername(String username) { this.username = username; } 
    public String getEmail() { return email; } 
    public String getPasswordHash() { return passwordHash; }
    public void setEmail(String email) { this.email = email; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getStatus() { return status; } 
    public void setStatus(String status) { this.status = status; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
}
