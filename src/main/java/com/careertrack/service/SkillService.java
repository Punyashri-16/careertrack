package com.careertrack.service;

import com.careertrack.dto.SkillDto;
import com.careertrack.entity.Skill;
import com.careertrack.entity.SkillCategory;
import java.util.List;
import java.util.Map;

public interface SkillService {

    List<Skill> getUserSkills(Long userId, SkillCategory category);

    SkillDto getSkillDto(Long userId, Long skillId);

    Skill createSkill(Long userId, SkillDto dto);

    Skill updateSkill(Long userId, Long skillId, SkillDto dto);

    void deleteSkill(Long userId, Long skillId);

    double getAverageProgress(Long userId);

    Map<String, Double> getCategoryAverageProgress(Long userId);
}
