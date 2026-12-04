package com.careertrack.dto;

import com.careertrack.entity.AptitudeCategory;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class QuizResultDto {

    private Long attemptId;
    private AptitudeCategory category;
    private int totalQuestions;
    private int correctAnswers;
    private double scorePercentage;
    private int timeTakenSeconds;
    private LocalDateTime completedAt;
    private List<QuizQuestionReviewDto> questionReviews = new ArrayList<>();

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public AptitudeCategory getCategory() {
        return category;
    }

    public void setCategory(AptitudeCategory category) {
        this.category = category;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public double getScorePercentage() {
        return scorePercentage;
    }

    public void setScorePercentage(double scorePercentage) {
        this.scorePercentage = scorePercentage;
    }

    public int getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(int timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public List<QuizQuestionReviewDto> getQuestionReviews() {
        return questionReviews;
    }

    public void setQuestionReviews(List<QuizQuestionReviewDto> questionReviews) {
        this.questionReviews = questionReviews;
    }
}
