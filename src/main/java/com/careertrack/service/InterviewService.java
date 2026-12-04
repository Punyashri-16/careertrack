package com.careertrack.service;

import com.careertrack.dto.InterviewQuestionViewDto;
import com.careertrack.entity.InterviewCategory;
import java.util.List;
import java.util.Map;

public interface InterviewService {

    List<InterviewQuestionViewDto> getQuestions(Long userId,
                                                InterviewCategory category,
                                                String search,
                                                String filter);

    boolean toggleFavorite(Long userId, Long questionId);

    boolean toggleCompleted(Long userId, Long questionId);

    Map<String, Long> getProgressStats(Long userId);
}
