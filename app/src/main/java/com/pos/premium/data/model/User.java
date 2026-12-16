package com.pos.premium.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String username;
    private String password;
    private boolean isPasswordHashed; 
    private String displayName;
    private String role; 
    private String avatarUrl;
    private boolean isActive;
    private long createdAt;

    public User() {
        this.isActive = true;
        this.createdAt = System.currentTimeMillis();
    }

    @Ignore
    public User(String username, String password, String displayName, String role) {
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.role = role;
        this.isActive = true;
        this.createdAt = System.currentTimeMillis();
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isPasswordHashed() {
        return isPasswordHashed;
    }

    public void setPasswordHashed(boolean passwordHashed) {
        this.isPasswordHashed = passwordHashed;
    }

    public String getDisplayName() {
        return displayName;
    }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isAdmin() {
        return UserRole.ADMIN.name().equals(role);
    }

    public boolean isCashier() {
        return UserRole.CASHIER.name().equals(role);
    }

    public UserRole getUserRole() {
        try {
            return UserRole.valueOf(role);
        } catch (Exception e) {
            return UserRole.CASHIER;
        }
    }
}
