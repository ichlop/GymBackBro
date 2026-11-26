package com.example.model;

/**
 * Enum για τους τύπους των αιθουσών
 */
public enum RoomType {
    PILATES("Pilates"),
    GROUP_PERSONAL("Group Personal"),
    OPENGYM("Open Gym");

    private final String displayName;

    RoomType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
