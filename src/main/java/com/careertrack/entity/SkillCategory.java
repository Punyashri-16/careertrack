package com.careertrack.entity;

public enum SkillCategory {
    PROGRAMMING_LANGUAGES("Programming Languages"),
    FRAMEWORKS("Frameworks"),
    DATABASES("Databases"),
    CORE_CS("Core Computer Science"),
    AI_ML("AI and Machine Learning"),
    SOFT_SKILLS("Soft Skills"),
    OTHER("Other");

    private final String displayName;

    SkillCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
