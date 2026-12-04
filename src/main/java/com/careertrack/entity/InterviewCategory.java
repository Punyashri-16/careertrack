package com.careertrack.entity;

public enum InterviewCategory {
    JAVA("Java", true),
    PYTHON("Python", true),
    C_CPP("C and C++", true),
    DSA("Data Structures and Algorithms", true),
    DBMS("DBMS", true),
    OS("Operating Systems", true),
    COMPUTER_NETWORKS("Computer Networks", true),
    OOP("Object-Oriented Programming", true),
    HR("HR Questions", false),
    COMMUNICATION("Communication", false),
    PROBLEM_SOLVING("Problem Solving", false),
    BEHAVIOURAL("Behavioural Questions", false);

    private final String displayName;
    private final boolean technical;

    InterviewCategory(String displayName, boolean technical) {
        this.displayName = displayName;
        this.technical = technical;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isTechnical() {
        return technical;
    }
}
