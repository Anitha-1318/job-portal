package com.jobportal.entity;

/**
 * Lifecycle status of a job posting.
 */
public enum JobStatus {
    ACTIVE("Active"),
    CLOSED("Closed"),
    DRAFT("Draft");

    private final String displayName;

    JobStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
