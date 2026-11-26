package com.example.model;

/**
 * Enum για τη διάρκεια της συνδρομής
 */
public enum MembershipDuration {
    MONTHLY("Μήνας", 1),
    QUARTERLY("Τρίμηνο", 3),
    SEMI_ANNUAL("Εξάμηνο", 6),
    ANNUAL("Χρόνο", 12);

    private final String displayName;
    private final int months;

    MembershipDuration(String displayName, int months) {
        this.displayName = displayName;
        this.months = months;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMonths() {
        return months;
    }
}
