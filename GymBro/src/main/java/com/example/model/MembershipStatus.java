package com.example.model;

/**
 * Enum για τη κατάσταση της συνδρομής
 */
public enum MembershipStatus {
    ACTIVE("Ενεργή"),
    EXPIRED("Λήξαν"),
    PAUSED("Σε Αναστολή"),
    CANCELLED("Ακυρώθηκε");

    private final String displayName;

    MembershipStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
