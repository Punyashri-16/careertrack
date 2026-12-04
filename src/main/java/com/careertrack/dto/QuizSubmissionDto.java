package com.careertrack.dto;

import com.careertrack.entity.AptitudeCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class QuizSubmissionDto {

    @NotNull(message = "Quiz category is required")
    private AptitudeCategory category;

    @NotEmpty(message = "Quiz question list cannot be empty")
    private List<Long> questionIds = new ArrayList<>();

    private Map<Long, String> selectedAnswers = new HashMap<>();

    @Min(0)
    private int timeTakenSeconds;

    public AptitudeCategory getCategory() {
        return category;
    }

    public void setCategory(AptitudeCategory category) {
        this.category = category;
    }

    public List<Long> getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(List<Long> questionIds) {
        this.questionIds = questionIds;
    }

    public Map<Long, String> getSelectedAnswers() {
        return selectedAnswers;
    }

    public void setSelectedAnswers(Map<Long, String> selectedAnswers) {
        this.selectedAnswers = selectedAnswers;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(int timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }
}
