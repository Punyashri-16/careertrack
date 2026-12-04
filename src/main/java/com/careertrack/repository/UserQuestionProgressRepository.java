package com.careertrack.repository;

import com.careertrack.entity.UserQuestionProgress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserQuestionProgressRepository extends JpaRepository<UserQuestionProgress, Long> {

    List<UserQuestionProgress> findByUserId(Long userId);

    Optional<UserQuestionProgress> findByUserIdAndQuestionId(Long userId, Long questionId);

    long countByUserIdAndCompletedTrue(Long userId);

    long countByUserIdAndFavoriteTrue(Long userId);
}
