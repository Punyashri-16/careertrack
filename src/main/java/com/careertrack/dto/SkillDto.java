package com.careertrack.dto;

import com.careertrack.entity.LearningStatus;
import com.careertrack.entity.ProficiencyLevel;
import com.careertrack.entity.SkillCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SkillDto {

    private Long id;

    @NotBlank(message = "Skill name is required")
    @Size(max = 100, message = "Skill name cannot exceed 100 characters")
    private String name;

    @NotNull(message = "Skill category is required")
    private SkillCategory category = SkillCategory.PROGRAMMING_LANGUAGES;

    @NotNull(message = "Current proficiency is required")
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.BEGINNER;

    @Min(value = 0, message = "Progress must be between 0 and 100")
    @Max(value = 100, message = "Progress must be between 0 and 100")
    private int progressPercentage = 0;

    @NotNull(message = "Learning status is required")
    private LearningStatus learningStatus = LearningStatus.IN_PROGRESS;

    @NotNull(message = "Target proficiency is required")
    private ProficiencyLevel targetProficiency = ProficiencyLevel.ADVANCED;

    @Size(max = 2000, message = "Notes cannot exceed 2000 characters")
    private String notes;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public SkillCategory getCategory() {
        return category;
    }

    public void setCategory(SkillCategory category) {
        this.category = category;
    }

    public ProficiencyLevel getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(ProficiencyLevel proficiencyLevel) {
        this.proficiencyLevel = proficiencyLevel;
    }

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(int progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public LearningStatus getLearningStatus() {
        return learningStatus;
    }

    public void setLearningStatus(LearningStatus learningStatus) {
        this.learningStatus = learningStatus;
    }

    public ProficiencyLevel getTargetProficiency() {
        return targetProficiency;
    }

    public void setTargetProficiency(ProficiencyLevel targetProficiency) {
        this.targetProficiency = targetProficiency;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
