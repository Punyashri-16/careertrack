package com.careertrack.service;

import com.careertrack.dto.AptitudeQuestionViewDto;
import com.careertrack.dto.QuizResultDto;
import com.careertrack.dto.QuizSubmissionDto;
import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.QuizAttempt;
import java.util.List;
import java.util.Map;

public interface AptitudeService {

    Map<AptitudeCategory, Long> getCategoryQuestionCounts();

    List<AptitudeQuestionViewDto> getQuestionsForQuiz(AptitudeCategory category);

    QuizResultDto submitQuiz(Long userId, QuizSubmissionDto submission);

    QuizResultDto getAttemptResult(Long userId, Long attemptId);

    List<QuizAttempt> getAttemptHistory(Long userId);
}
