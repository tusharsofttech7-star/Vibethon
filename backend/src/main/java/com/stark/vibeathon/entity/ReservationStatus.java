package com.stark.vibeathon.entity;

public enum ReservationStatus {
    CONFIRMED,
    CHECKED_IN,
    SEATED,
    COMPLETED,
    CANCELLED,
    NO_SHOW;

    public boolean isActiveSlot() {
        return this == CONFIRMED || this == CHECKED_IN || this == SEATED;
    }
}
