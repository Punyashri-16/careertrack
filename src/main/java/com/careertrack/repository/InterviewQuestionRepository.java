package com.careertrack.repository;

import com.careertrack.entity.InterviewCategory;
import com.careertrack.entity.InterviewQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {

    List<InterviewQuestion> findAllByOrderByCategoryAscIdAsc();

    @Query("""
            SELECT q FROM InterviewQuestion q
            WHERE (:category IS NULL OR q.category = :category)
              AND (:search IS NULL OR LOWER(q.questionText) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(q.tags) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY q.category ASC, q.id ASC
            """)
    List<InterviewQuestion> searchQuestions(@Param("category") InterviewCategory category,
                                            @Param("search") String search);
}
