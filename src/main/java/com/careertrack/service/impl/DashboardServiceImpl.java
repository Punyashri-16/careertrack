package com.careertrack.service.impl;

import com.careertrack.dto.DashboardSummaryDto;
import com.careertrack.entity.ApplicationStatus;
import com.careertrack.entity.QuizAttempt;
import com.careertrack.entity.Resume;
import com.careertrack.entity.User;
import com.careertrack.repository.InterviewQuestionRepository;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.QuizAttemptRepository;
import com.careertrack.repository.ResumeRepository;
import com.careertrack.repository.SkillRepository;
import com.careertrack.repository.UserQuestionProgressRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.DashboardService;
import com.careertrack.service.SkillService;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl extends BaseUserOwnedService implements DashboardService {

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd MMM");

    private final JobApplicationRepository jobApplicationRepository;
    private final SkillRepository skillRepository;
    private final SkillService skillService;
    private final InterviewQuestionRepository interviewQuestionRepository;
    private final UserQuestionProgressRepository questionProgressRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final ResumeRepository resumeRepository;
    private final ActivityLogService activityLogService;

    public DashboardServiceImpl(UserRepository userRepository,
                                JobApplicationRepository jobApplicationRepository,
                                SkillRepository skillRepository,
                                SkillService skillService,
                                InterviewQuestionRepository interviewQuestionRepository,
                                UserQuestionProgressRepository questionProgressRepository,
                                QuizAttemptRepository quizAttemptRepository,
                                ResumeRepository resumeRepository,
                                ActivityLogService activityLogService) {
        super(userRepository);
        this.jobApplicationRepository = jobApplicationRepository;
        this.skillRepository = skillRepository;
        this.skillService = skillService;
        this.interviewQuestionRepository = interviewQuestionRepository;
        this.questionProgressRepository = questionProgressRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.resumeRepository = resumeRepository;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto buildDashboardSummary(Long userId) {
        User user = requireUser(userId);
        DashboardSummaryDto summary = new DashboardSummaryDto();
        summary.setStudentName(user.getFullName());

        long totalApps = jobApplicationRepository.countByUserId(userId);
        long applied = jobApplicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.APPLIED);
        long assessment = jobApplicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.ASSESSMENT);
        long interview = jobApplicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.INTERVIEW);

        summary.setTotalApplications(totalApps);
        summary.setApplicationsInProgress(applied + assessment + interview);
        summary.setInterviewsScheduled(interview);

        Map<String, Long> jobStatusCounts = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            jobStatusCounts.put(status.getDisplayName(), jobApplicationRepository.countByUserIdAndStatus(userId, status));
        }
        summary.setJobStatusCounts(jobStatusCounts);

        long totalSkills = skillRepository.countByUserId(userId);
        double avgSkillProgress = Math.round(skillService.getAverageProgress(userId) * 10.0) / 10.0;
        summary.setTotalSkills(totalSkills);
        summary.setAverageSkillProgress(avgSkillProgress);
        summary.setSkillCategoryProgress(skillService.getCategoryAverageProgress(userId));

        long totalInterviewQuestions = interviewQuestionRepository.count();
        long completedInterview = questionProgressRepository.countByUserIdAndCompletedTrue(userId);
        summary.setTotalInterviewQuestions(totalInterviewQuestions);
        summary.setCompletedInterviewQuestions(completedInterview);

        List<QuizAttempt> allAttempts = quizAttemptRepository.findByUserIdOrderByCompletedAtDesc(userId);
        summary.setQuizAttemptsCount(allAttempts.size());
        double avgAptitude = allAttempts.isEmpty()
                ? 0.0
                : Math.round(allAttempts.stream().mapToDouble(QuizAttempt::getScorePercentage).average().orElse(0.0) * 10.0) / 10.0;
        summary.setAverageAptitudeScore(avgAptitude);

        List<QuizAttempt> recentChartAttempts = quizAttemptRepository.findTop10ByUserIdOrderByCompletedAtAsc(userId);
        List<String> attemptLabels = new ArrayList<>();
        List<Double> attemptScores = new ArrayList<>();
        for (QuizAttempt attempt : recentChartAttempts) {
            attemptLabels.add(attempt.getCategory().getDisplayName().split(" ")[0]
                    + " (" + attempt.getCompletedAt().format(SHORT_DATE) + ")");
            attemptScores.add(attempt.getScorePercentage());
        }
        summary.setAptitudeAttemptLabels(attemptLabels);
        summary.setAptitudeAttemptScores(attemptScores);

        long resumeCount = resumeRepository.countByUserId(userId);
        Resume primaryResume = resumeRepository.findByUserIdAndPrimaryResumeTrue(userId).orElse(null);
        summary.setResumeCount(resumeCount);
        summary.setPrimaryResume(primaryResume);

        summary.setRecentActivities(activityLogService.getRecentActivities(userId));
        summary.setPlacementReadinessScore(calculateReadinessScore(
                user, totalApps, avgSkillProgress, completedInterview, totalInterviewQuestions, avgAptitude, resumeCount));

        return summary;
    }

    /**
     * Computes a 0-100 placement preparation index from verified database records:
     * Profile (10%) + Job Pipeline (25%) + Skills (25%) + Interview Prep (20%) + Aptitude (10%) + Resume (10%).
     */
    private int calculateReadinessScore(User user,
                                        long totalApps,
                                        double avgSkillProgress,
                                        long completedInterview,
                                        long totalInterview,
                                        double avgAptitude,
                                        long resumeCount) {
        double profileScore = 0;
        if (user.getCollege() != null && !user.getCollege().isBlank()) profileScore += 3.5;
        if (user.getDegreeBranch() != null && !user.getDegreeBranch().isBlank()) profileScore += 3.5;
        if (user.getBio() != null && !user.getBio().isBlank()) profileScore += 3.0;

        double appScore = Math.min(25.0, totalApps * 5.0);
        double skillScore = (avgSkillProgress / 100.0) * 25.0;
        double interviewScore = totalInterview > 0
                ? ((double) completedInterview / totalInterview) * 20.0
                : 0.0;
        double aptitudeScore = (avgAptitude / 100.0) * 10.0;
        double resumeScore = resumeCount > 0 ? 10.0 : 0.0;

        int total = (int) Math.round(profileScore + appScore + skillScore + interviewScore + aptitudeScore + resumeScore);
        return Math.max(0, Math.min(100, total));
    }
}
