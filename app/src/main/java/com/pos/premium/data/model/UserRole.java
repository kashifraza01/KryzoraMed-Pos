package com.pos.premium.data.model;

public enum UserRole {
    ADMIN("Admin"),
    CASHIER("Cashier");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
