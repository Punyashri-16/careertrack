package com.careertrack.entity;

public enum AptitudeCategory {
    QUANTITATIVE("Quantitative Aptitude", "Numbers, percentages, ratios, probability, time & work"),
    LOGICAL("Logical Reasoning", "Syllogisms, sequences, coding-decoding, blood relations"),
    VERBAL("Verbal Ability", "Grammar, synonyms, reading comprehension, sentence correction"),
    DATA_INTERPRETATION("Data Interpretation", "Tables, bar charts, ratios, growth rates and percentages");

    private final String displayName;
    private final String description;

    AptitudeCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
