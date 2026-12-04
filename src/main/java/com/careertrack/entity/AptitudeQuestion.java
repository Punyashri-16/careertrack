package com.careertrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "aptitude_questions", indexes = {
        @Index(name = "idx_aq_category", columnList = "category")
})
public class AptitudeQuestion extends BaseAuditEntity {

    @NotBlank(message = "Question text is required")
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @NotBlank(message = "Option A is required")
    @Size(max = 500)
    @Column(name = "option_a", nullable = false, length = 500)
    private String optionA;

    @NotBlank(message = "Option B is required")
    @Size(max = 500)
    @Column(name = "option_b", nullable = false, length = 500)
    private String optionB;

    @NotBlank(message = "Option C is required")
    @Size(max = 500)
    @Column(name = "option_c", nullable = false, length = 500)
    private String optionC;

    @NotBlank(message = "Option D is required")
    @Size(max = 500)
    @Column(name = "option_d", nullable = false, length = 500)
    private String optionD;

    @NotBlank(message = "Correct option is required")
    @Pattern(regexp = "^[ABCD]$", message = "Correct option must be A, B, C, or D")
    @Column(name = "correct_option", nullable = false, length = 1)
    private String correctOption;

    @NotBlank(message = "Explanation is required")
    @Column(name = "explanation", nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @NotNull(message = "Category is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 40)
    private AptitudeCategory category;

    @NotNull(message = "Difficulty is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 20)
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    public String getOptionText(String optionKey) {
        if (optionKey == null) {
            return "";
        }
        return switch (optionKey) {
            case "A" -> optionA;
            case "B" -> optionB;
            case "C" -> optionC;
            case "D" -> optionD;
            default -> "";
        };
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public AptitudeCategory getCategory() {
        return category;
    }

    public void setCategory(AptitudeCategory category) {
        this.category = category;
    }

    public DifficultyLevel getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }
}
