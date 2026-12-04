package com.careertrack.dto;

import com.careertrack.entity.ActivityLog;
import com.careertrack.entity.Resume;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardSummaryDto {

    private String studentName;
    private long totalApplications;
    private long applicationsInProgress;
    private long interviewsScheduled;
    private long totalSkills;
    private double averageSkillProgress;
    private long completedInterviewQuestions;
    private long totalInterviewQuestions;
    private long quizAttemptsCount;
    private double averageAptitudeScore;
    private long resumeCount;
    private Resume primaryResume;
    private int placementReadinessScore;

    private Map<String, Long> jobStatusCounts = new LinkedHashMap<>();
    private Map<String, Double> skillCategoryProgress = new LinkedHashMap<>();
    private List<String> aptitudeAttemptLabels = new ArrayList<>();
    private List<Double> aptitudeAttemptScores = new ArrayList<>();
    private List<ActivityLog> recentActivities = new ArrayList<>();

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getApplicationsInProgress() {
        return applicationsInProgress;
    }

    public void setApplicationsInProgress(long applicationsInProgress) {
        this.applicationsInProgress = applicationsInProgress;
    }

    public long getInterviewsScheduled() {
        return interviewsScheduled;
    }

    public void setInterviewsScheduled(long interviewsScheduled) {
        this.interviewsScheduled = interviewsScheduled;
    }

    public long getTotalSkills() {
        return totalSkills;
    }

    public void setTotalSkills(long totalSkills) {
        this.totalSkills = totalSkills;
    }

    public double getAverageSkillProgress() {
        return averageSkillProgress;
    }

    public void setAverageSkillProgress(double averageSkillProgress) {
        this.averageSkillProgress = averageSkillProgress;
    }

    public long getCompletedInterviewQuestions() {
        return completedInterviewQuestions;
    }

    public void setCompletedInterviewQuestions(long completedInterviewQuestions) {
        this.completedInterviewQuestions = completedInterviewQuestions;
    }

    public long getTotalInterviewQuestions() {
        return totalInterviewQuestions;
    }

    public void setTotalInterviewQuestions(long totalInterviewQuestions) {
        this.totalInterviewQuestions = totalInterviewQuestions;
    }

    public long getQuizAttemptsCount() {
        return quizAttemptsCount;
    }

    public void setQuizAttemptsCount(long quizAttemptsCount) {
        this.quizAttemptsCount = quizAttemptsCount;
    }

    public double getAverageAptitudeScore() {
        return averageAptitudeScore;
    }

    public void setAverageAptitudeScore(double averageAptitudeScore) {
        this.averageAptitudeScore = averageAptitudeScore;
    }

    public long getResumeCount() {
        return resumeCount;
    }

    public void setResumeCount(long resumeCount) {
        this.resumeCount = resumeCount;
    }

    public Resume getPrimaryResume() {
        return primaryResume;
    }

    public void setPrimaryResume(Resume primaryResume) {
        this.primaryResume = primaryResume;
    }

    public int getPlacementReadinessScore() {
        return placementReadinessScore;
    }

    public void setPlacementReadinessScore(int placementReadinessScore) {
        this.placementReadinessScore = placementReadinessScore;
    }

    public Map<String, Long> getJobStatusCounts() {
        return jobStatusCounts;
    }

    public void setJobStatusCounts(Map<String, Long> jobStatusCounts) {
        this.jobStatusCounts = jobStatusCounts;
    }

    public Map<String, Double> getSkillCategoryProgress() {
        return skillCategoryProgress;
    }

    public void setSkillCategoryProgress(Map<String, Double> skillCategoryProgress) {
        this.skillCategoryProgress = skillCategoryProgress;
    }

    public List<String> getAptitudeAttemptLabels() {
        return aptitudeAttemptLabels;
    }

    public void setAptitudeAttemptLabels(List<String> aptitudeAttemptLabels) {
        this.aptitudeAttemptLabels = aptitudeAttemptLabels;
    }

    public List<Double> getAptitudeAttemptScores() {
        return aptitudeAttemptScores;
    }

    public void setAptitudeAttemptScores(List<Double> aptitudeAttemptScores) {
        this.aptitudeAttemptScores = aptitudeAttemptScores;
    }

    public List<ActivityLog> getRecentActivities() {
        return recentActivities;
    }

    public void setRecentActivities(List<ActivityLog> recentActivities) {
        this.recentActivities = recentActivities;
    }
}
