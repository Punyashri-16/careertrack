package com.careertrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.careertrack.dto.AptitudeQuestionViewDto;
import com.careertrack.dto.QuizResultDto;
import com.careertrack.dto.QuizSubmissionDto;
import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.AptitudeQuestion;
import com.careertrack.entity.DifficultyLevel;
import com.careertrack.entity.QuizAttempt;
import com.careertrack.entity.User;
import com.careertrack.exception.InvalidQuizSubmissionException;
import com.careertrack.repository.AptitudeQuestionRepository;
import com.careertrack.repository.QuizAttemptRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.impl.AptitudeServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AptitudeServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AptitudeQuestionRepository questionRepository;
    @Mock
    private QuizAttemptRepository attemptRepository;
    @Mock
    private ActivityLogService activityLogService;

    private AptitudeServiceImpl aptitudeService;
    private User student;

    @BeforeEach
    void setUp() {
        aptitudeService = new AptitudeServiceImpl(
                userRepository, questionRepository, attemptRepository, activityLogService, new ObjectMapper());
        student = new User();
        student.setId(10L);
        student.setFullName("Student");
        student.setEmail("student@college.edu");
    }

    @Test
    void getQuestionsForQuiz_returnsProjectionWithoutCorrectAnswers() {
        AptitudeQuestion q = buildQuestion(1L, AptitudeCategory.QUANTITATIVE, "B");
        when(questionRepository.findByCategoryOrderByIdAsc(AptitudeCategory.QUANTITATIVE))
                .thenReturn(List.of(q));

        List<AptitudeQuestionViewDto> views = aptitudeService.getQuestionsForQuiz(AptitudeCategory.QUANTITATIVE);

        assertThat(views).hasSize(1);
        assertThat(views.get(0).getQuestionText()).isEqualTo("Sample Q1");
    }

    @Test
    void submitQuiz_calculatesScoreOnBackendAndPersistsAttempt() {
        AptitudeQuestion q1 = buildQuestion(1L, AptitudeCategory.LOGICAL, "A");
        AptitudeQuestion q2 = buildQuestion(2L, AptitudeCategory.LOGICAL, "C");
        AptitudeQuestion q3 = buildQuestion(3L, AptitudeCategory.LOGICAL, "D");

        when(userRepository.findById(10L)).thenReturn(Optional.of(student));
        when(questionRepository.findAllById(List.of(1L, 2L, 3L))).thenReturn(List.of(q1, q2, q3));
        when(attemptRepository.save(any(QuizAttempt.class))).thenAnswer(inv -> {
            QuizAttempt attempt = inv.getArgument(0);
            attempt.setId(99L);
            return attempt;
        });

        QuizSubmissionDto submission = new QuizSubmissionDto();
        submission.setCategory(AptitudeCategory.LOGICAL);
        submission.setQuestionIds(List.of(1L, 2L, 3L));
        submission.setSelectedAnswers(Map.of(1L, "A", 2L, "B", 3L, "D")); // 2 out of 3 correct
        submission.setTimeTakenSeconds(85);

        QuizResultDto result = aptitudeService.submitQuiz(10L, submission);

        assertThat(result.getAttemptId()).isEqualTo(99L);
        assertThat(result.getTotalQuestions()).isEqualTo(3);
        assertThat(result.getCorrectAnswers()).isEqualTo(2);
        assertThat(result.getScorePercentage()).isEqualTo(66.7);
        assertThat(result.getQuestionReviews()).hasSize(3);
        assertThat(result.getQuestionReviews().get(1).isCorrect()).isFalse();
        assertThat(result.getQuestionReviews().get(1).getCorrectOption()).isEqualTo("C");
    }

    @Test
    void submitQuiz_rejectsTamperedOptionValue() {
        AptitudeQuestion q1 = buildQuestion(1L, AptitudeCategory.VERBAL, "A");
        when(userRepository.findById(10L)).thenReturn(Optional.of(student));
        when(questionRepository.findAllById(List.of(1L))).thenReturn(List.of(q1));

        QuizSubmissionDto submission = new QuizSubmissionDto();
        submission.setCategory(AptitudeCategory.VERBAL);
        submission.setQuestionIds(List.of(1L));
        submission.setSelectedAnswers(Map.of(1L, "Z"));

        assertThatThrownBy(() -> aptitudeService.submitQuiz(10L, submission))
                .isInstanceOf(InvalidQuizSubmissionException.class);
    }

    private AptitudeQuestion buildQuestion(Long id, AptitudeCategory category, String correct) {
        AptitudeQuestion q = new AptitudeQuestion();
        q.setId(id);
        q.setCategory(category);
        q.setDifficulty(DifficultyLevel.MEDIUM);
        q.setQuestionText("Sample Q" + id);
        q.setOptionA("Opt A");
        q.setOptionB("Opt B");
        q.setOptionC("Opt C");
        q.setOptionD("Opt D");
        q.setCorrectOption(correct);
        q.setExplanation("Explanation " + id);
        return q;
    }
}
