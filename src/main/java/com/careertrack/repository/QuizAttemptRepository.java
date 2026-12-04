package com.careertrack.repository;

import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.QuizAttempt;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findByUserIdOrderByCompletedAtDesc(Long userId);

    List<QuizAttempt> findTop10ByUserIdOrderByCompletedAtAsc(Long userId);

    List<QuizAttempt> findByUserIdAndCategoryOrderByCompletedAtDesc(Long userId, AptitudeCategory category);

    Optional<QuizAttempt> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
