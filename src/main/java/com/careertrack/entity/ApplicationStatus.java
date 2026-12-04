package com.careertrack.entity;

public enum ApplicationStatus {
    INTERESTED("Interested", "badge-soft-secondary"),
    APPLIED("Applied", "badge-soft-primary"),
    ASSESSMENT("Assessment", "badge-soft-info"),
    INTERVIEW("Interview", "badge-soft-warning"),
    SELECTED("Selected", "badge-soft-success"),
    REJECTED("Rejected", "badge-soft-danger");

    private final String displayName;
    private final String badgeClass;

    ApplicationStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
