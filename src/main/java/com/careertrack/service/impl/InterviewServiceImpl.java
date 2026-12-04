package com.careertrack.service.impl;

import com.careertrack.dto.InterviewQuestionViewDto;
import com.careertrack.entity.InterviewCategory;
import com.careertrack.entity.InterviewQuestion;
import com.careertrack.entity.User;
import com.careertrack.entity.UserQuestionProgress;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.InterviewQuestionRepository;
import com.careertrack.repository.UserQuestionProgressRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.InterviewService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InterviewServiceImpl extends BaseUserOwnedService implements InterviewService {

    private final InterviewQuestionRepository questionRepository;
    private final UserQuestionProgressRepository progressRepository;
    private final ActivityLogService activityLogService;

    public InterviewServiceImpl(UserRepository userRepository,
                                InterviewQuestionRepository questionRepository,
                                UserQuestionProgressRepository progressRepository,
                                ActivityLogService activityLogService) {
        super(userRepository);
        this.questionRepository = questionRepository;
        this.progressRepository = progressRepository;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterviewQuestionViewDto> getQuestions(Long userId,
                                                       InterviewCategory category,
                                                       String search,
                                                       String filter) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        List<InterviewQuestion> questions = questionRepository.searchQuestions(category, normalizedSearch);

        List<UserQuestionProgress> progressList = progressRepository.findByUserId(userId);
        Map<Long, UserQuestionProgress> progressByQuestionId = new HashMap<>();
        for (UserQuestionProgress progress : progressList) {
            progressByQuestionId.put(progress.getQuestion().getId(), progress);
        }

        List<InterviewQuestionViewDto> results = new ArrayList<>();
        for (InterviewQuestion question : questions) {
            UserQuestionProgress progress = progressByQuestionId.get(question.getId());
            boolean isFavorite = progress != null && progress.isFavorite();
            boolean isCompleted = progress != null && progress.isCompleted();

            if ("favorites".equalsIgnoreCase(filter) && !isFavorite) {
                continue;
            }
            if ("completed".equalsIgnoreCase(filter) && !isCompleted) {
                continue;
            }
            if ("pending".equalsIgnoreCase(filter) && isCompleted) {
                continue;
            }
            if ("technical".equalsIgnoreCase(filter) && !question.isTechnical()) {
                continue;
            }
            if ("non-technical".equalsIgnoreCase(filter) && question.isTechnical()) {
                continue;
            }

            results.add(toViewDto(question, isFavorite, isCompleted));
        }
        return results;
    }

    @Override
    @Transactional
    public boolean toggleFavorite(Long userId, Long questionId) {
        UserQuestionProgress progress = getOrCreateProgress(userId, questionId);
        progress.setFavorite(!progress.isFavorite());
        progressRepository.save(progress);
        return progress.isFavorite();
    }

    @Override
    @Transactional
    public boolean toggleCompleted(Long userId, Long questionId) {
        UserQuestionProgress progress = getOrCreateProgress(userId, questionId);
        boolean nextState = !progress.isCompleted();
        progress.setCompleted(nextState);
        progressRepository.save(progress);
        if (nextState) {
            activityLogService.log(progress.getUser(), "Interview Prep", "Completed",
                    "Marked question in " + progress.getQuestion().getCategory().getDisplayName() + " as completed");
        }
        return nextState;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getProgressStats(Long userId) {
        long total = questionRepository.count();
        long completed = progressRepository.countByUserIdAndCompletedTrue(userId);
        long favorites = progressRepository.countByUserIdAndFavoriteTrue(userId);
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("total", total);
        stats.put("completed", completed);
        stats.put("favorites", favorites);
        stats.put("percentage", total > 0 ? Math.round((completed * 100.0) / total) : 0L);
        return stats;
    }

    private UserQuestionProgress getOrCreateProgress(Long userId, Long questionId) {
        return progressRepository.findByUserIdAndQuestionId(userId, questionId)
                .orElseGet(() -> {
                    User user = requireUser(userId);
                    InterviewQuestion question = questionRepository.findById(questionId)
                            .orElseThrow(() -> new ResourceNotFoundException("Interview question not found."));
                    UserQuestionProgress created = new UserQuestionProgress();
                    created.setUser(user);
                    created.setQuestion(question);
                    return created;
                });
    }

    private InterviewQuestionViewDto toViewDto(InterviewQuestion question, boolean favorite, boolean completed) {
        InterviewQuestionViewDto dto = new InterviewQuestionViewDto();
        dto.setId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setCategory(question.getCategory());
        dto.setDifficulty(question.getDifficulty());
        dto.setAnswer(question.getAnswer());
        dto.setExplanation(question.getExplanation());
        dto.setTags(question.getTags());
        dto.setFavorite(favorite);
        dto.setCompleted(completed);
        return dto;
    }
}
