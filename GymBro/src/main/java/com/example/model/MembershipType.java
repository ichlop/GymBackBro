package com.example.model;

/**
 * Enum για τους τύπους των συνδρομών
 */
public enum MembershipType {
    PILATES_ONLY("Pilates Only"),
    GROUP_PERSONAL_ONLY("Group Personal Only"),
    OPENGYM_ONLY("Open Gym Only"),
    PILATES_OPENGYM("Pilates + Unlimited Open Gym"),
    PILATES_GROUP("Pilates + Group Personal"),
    PILATES_GROUP_OPENGYM("Pilates + Group Personal + Unlimited Open Gym"),
    GROUP_OPENGYM("Group Personal + Unlimited Open Gym");

    private final String displayName;

    MembershipType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
