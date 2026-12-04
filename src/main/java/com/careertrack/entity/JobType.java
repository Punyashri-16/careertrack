package com.careertrack.entity;

public enum JobType {
    INTERNSHIP("Internship"),
    FULL_TIME("Full-time");

    private final String displayName;

    JobType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
