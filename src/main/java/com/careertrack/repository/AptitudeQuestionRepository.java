package com.careertrack.repository;

import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.AptitudeQuestion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AptitudeQuestionRepository extends JpaRepository<AptitudeQuestion, Long> {

    List<AptitudeQuestion> findByCategoryOrderByIdAsc(AptitudeCategory category);

    long countByCategory(AptitudeCategory category);
}
