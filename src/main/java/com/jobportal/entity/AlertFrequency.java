package com.jobportal.entity;

/**
 * Notification frequency for job alerts.
 */
public enum AlertFrequency {
    DAILY("Daily"),
    WEEKLY("Weekly");

    private final String displayName;

    AlertFrequency(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
