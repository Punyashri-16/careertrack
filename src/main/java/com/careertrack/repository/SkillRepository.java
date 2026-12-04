package com.careertrack.repository;

import com.careertrack.entity.Skill;
import com.careertrack.entity.SkillCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByUserIdOrderByUpdatedAtDesc(Long userId);

    List<Skill> findByUserIdAndCategoryOrderByProgressPercentageDesc(Long userId, SkillCategory category);

    Optional<Skill> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);
}
