package com.stark.vibeathon.entity;

public enum Role {
    MANAGER,
    WAITER,
    ADMIN,
    STAFF,
    CUSTOMER;

    public boolean isManager() {
        return this == MANAGER || this == ADMIN;
    }

    public boolean isWaiter() {
        return this == WAITER || this == STAFF;
    }

    public boolean isEmployee() {
        return isManager() || isWaiter();
    }
}
