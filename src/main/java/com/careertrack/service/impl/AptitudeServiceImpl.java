package com.careertrack.service.impl;

import com.careertrack.dto.AptitudeQuestionViewDto;
import com.careertrack.dto.QuizQuestionReviewDto;
import com.careertrack.dto.QuizResultDto;
import com.careertrack.dto.QuizSubmissionDto;
import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.QuizAttempt;
import com.careertrack.entity.User;
import com.careertrack.exception.InvalidQuizSubmissionException;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.AptitudeQuestionRepository;
import com.careertrack.repository.QuizAttemptRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.AptitudeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AptitudeServiceImpl extends BaseUserOwnedService implements AptitudeService {

    private final AptitudeQuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final ActivityLogService activityLogService;
    private final ObjectMapper objectMapper;

    public AptitudeServiceImpl(UserRepository userRepository,
                               AptitudeQuestionRepository questionRepository,
                               QuizAttemptRepository attemptRepository,
                               ActivityLogService activityLogService,
                               ObjectMapper objectMapper) {
        super(userRepository);
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.activityLogService = activityLogService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<AptitudeCategory, Long> getCategoryQuestionCounts() {
        Map<AptitudeCategory, Long> counts = new EnumMap<>(AptitudeCategory.class);
        for (AptitudeCategory category : AptitudeCategory.values()) {
            counts.put(category, questionRepository.countByCategory(category));
        }
        return counts;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AptitudeQuestionViewDto> getQuestionsForQuiz(AptitudeCategory category) {
        if (category == null) {
            throw new InvalidQuizSubmissionException("Please select an aptitude category.");
        }
        List<AptitudeQuestion> questions = questionRepository.findByCategoryOrderByIdAsc(category);
        if (questions.isEmpty()) {
            throw new ResourceNotFoundException("No aptitude questions available for " + category.getDisplayName());
        }
        List<AptitudeQuestionViewDto> viewList = new ArrayList<>();
        for (AptitudeQuestion q : questions) {
            AptitudeQuestionViewDto dto = new AptitudeQuestionViewDto();
            dto.setId(q.getId());
            dto.setQuestionText(q.getQuestionText());
            dto.setOptionA(q.getOptionA());
            dto.setOptionB(q.getOptionB());
            dto.setOptionC(q.getOptionC());
            dto.setOptionD(q.getOptionD());
            dto.setCategory(q.getCategory());
            dto.setDifficulty(q.getDifficulty());
            viewList.add(dto);
        }
        return viewList;
    }

    @Override
    @Transactional
    public QuizResultDto submitQuiz(Long userId, QuizSubmissionDto submission) {
        if (submission == null || submission.getCategory() == null
                || submission.getQuestionIds() == null || submission.getQuestionIds().isEmpty()) {
            throw new InvalidQuizSubmissionException("Quiz submission is missing question data.");
        }

        User user = requireUser(userId);
        List<AptitudeQuestion> dbQuestions = questionRepository.findAllById(submission.getQuestionIds());
        Map<Long, AptitudeQuestion> questionById = new HashMap<>();
        for (AptitudeQuestion q : dbQuestions) {
            questionById.put(q.getId(), q);
        }

        List<QuizQuestionReviewDto> reviews = new ArrayList<>();
        int correctCount = 0;

        for (Long qId : submission.getQuestionIds()) {
            AptitudeQuestion question = questionById.get(qId);
            if (question == null || question.getCategory() != submission.getCategory()) {
                throw new InvalidQuizSubmissionException("Submitted quiz contains invalid or mismatched questions.");
            }

            String rawSelected = submission.getSelectedAnswers() != null
                    ? submission.getSelectedAnswers().get(qId)
                    : null;
            String normalizedSelected = normalizeOption(rawSelected);
            boolean isCorrect = normalizedSelected != null
                    && normalizedSelected.equalsIgnoreCase(question.getCorrectOption());
            if (isCorrect) {
                correctCount++;
            }

            QuizQuestionReviewDto review = new QuizQuestionReviewDto();
            review.setQuestionId(question.getId());
            review.setQuestionText(question.getQuestionText());
            review.setOptionA(question.getOptionA());
            review.setOptionB(question.getOptionB());
            review.setOptionC(question.getOptionC());
            review.setOptionD(question.getOptionD());
            review.setSelectedOption(normalizedSelected);
            review.setCorrectOption(question.getCorrectOption());
            review.setCorrect(isCorrect);
            review.setExplanation(question.getExplanation());
            reviews.add(review);
        }

        int total = reviews.size();
        double percentage = Math.round(((double) correctCount / total) * 1000.0) / 10.0;

        QuizAttempt attempt = new QuizAttempt();
        attempt.setUser(user);
        attempt.setCategory(submission.getCategory());
        attempt.setTotalQuestions(total);
        attempt.setCorrectAnswers(correctCount);
        attempt.setScorePercentage(percentage);
        attempt.setTimeTakenSeconds(Math.max(0, submission.getTimeTakenSeconds()));
        attempt.setCompletedAt(LocalDateTime.now());
        attempt.setReviewDetailsJson(serializeReviews(reviews));

        QuizAttempt saved = attemptRepository.save(attempt);
        activityLogService.log(user, "Aptitude Practice", "Quiz Completed",
                "Scored " + percentage + "% (" + correctCount + "/" + total + ") in "
                        + submission.getCategory().getDisplayName());

        return toResultDto(saved, reviews);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizResultDto getAttemptResult(Long userId, Long attemptId) {
        QuizAttempt attempt = attemptRepository.findByIdAndUserId(attemptId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found or access denied."));
        List<QuizQuestionReviewDto> reviews = deserializeReviews(attempt.getReviewDetailsJson());
        return toResultDto(attempt, reviews);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttempt> getAttemptHistory(Long userId) {
        return attemptRepository.findByUserIdOrderByCompletedAtDesc(userId);
    }

    private String normalizeOption(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String trimmed = raw.trim().toUpperCase(Locale.ROOT);
        if (!List.of("A", "B", "C", "D").contains(trimmed)) {
            throw new InvalidQuizSubmissionException("Invalid option selected: " + raw);
        }
        return trimmed;
    }

    private String serializeReviews(List<QuizQuestionReviewDto> reviews) {
        try {
            return objectMapper.writeValueAsString(reviews);
        } catch (JsonProcessingException ex) {
            throw new InvalidQuizSubmissionException("Could not save quiz review breakdown.");
        }
    }

    private List<QuizQuestionReviewDto> deserializeReviews(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            return List.of();
        }
    }

    private QuizResultDto toResultDto(QuizAttempt attempt, List<QuizQuestionReviewDto> reviews) {
        QuizResultDto dto = new QuizResultDto();
        dto.setAttemptId(attempt.getId());
        dto.setCategory(attempt.getCategory());
        dto.setTotalQuestions(attempt.getTotalQuestions());
        dto.setCorrectAnswers(attempt.getCorrectAnswers());
        dto.setScorePercentage(attempt.getScorePercentage());
        dto.setTimeTakenSeconds(attempt.getTimeTakenSeconds());
        dto.setCompletedAt(attempt.getCompletedAt());
        dto.setQuestionReviews(reviews);
        return dto;
    }
}
