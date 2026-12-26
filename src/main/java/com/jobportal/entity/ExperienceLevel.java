package com.jobportal.entity;

/**
 * Experience levels for job postings.
 */
public enum ExperienceLevel {
    ENTRY("Entry Level"),
    MID("Mid Level"),
    SENIOR("Senior Level");

    private final String displayName;

    ExperienceLevel(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
