package com.autoservice.model;

public enum RepairStatus {
    PENDING("În așteptare"),
    IN_PROGRESS("În lucru"),
    COMPLETED("Finalizat"),
    CANCELLED("Anulat");

    private final String displayName;

    RepairStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
