package com.careertrack.service.impl;

import com.careertrack.dto.SkillDto;
import com.careertrack.entity.Skill;
import com.careertrack.entity.SkillCategory;
import com.careertrack.entity.User;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.SkillRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.SkillService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SkillServiceImpl extends BaseUserOwnedService implements SkillService {

    private final SkillRepository skillRepository;
    private final ActivityLogService activityLogService;

    public SkillServiceImpl(UserRepository userRepository,
                            SkillRepository skillRepository,
                            ActivityLogService activityLogService) {
        super(userRepository);
        this.skillRepository = skillRepository;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> getUserSkills(Long userId, SkillCategory category) {
        if (category == null) {
            return skillRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        }
        return skillRepository.findByUserIdAndCategoryOrderByProgressPercentageDesc(userId, category);
    }

    @Override
    @Transactional(readOnly = true)
    public SkillDto getSkillDto(Long userId, Long skillId) {
        Skill skill = requireOwnedSkill(userId, skillId);
        return toDto(skill);
    }

    @Override
    @Transactional
    public Skill createSkill(Long userId, SkillDto dto) {
        User user = requireUser(userId);
        Skill skill = new Skill();
        skill.setUser(user);
        applyDto(skill, dto);

        Skill saved = skillRepository.save(skill);
        activityLogService.log(user, "Skill Tracker", "Added",
                "Started tracking " + saved.getName() + " (" + saved.getProgressPercentage() + "%)");
        return saved;
    }

    @Override
    @Transactional
    public Skill updateSkill(Long userId, Long skillId, SkillDto dto) {
        Skill skill = requireOwnedSkill(userId, skillId);
        applyDto(skill, dto);

        Skill saved = skillRepository.save(skill);
        activityLogService.log(skill.getUser(), "Skill Tracker", "Updated",
                "Updated " + saved.getName() + " to " + saved.getProgressPercentage() + "%");
        return saved;
    }

    @Override
    @Transactional
    public void deleteSkill(Long userId, Long skillId) {
        Skill skill = requireOwnedSkill(userId, skillId);
        String skillName = skill.getName();
        User user = skill.getUser();
        skillRepository.delete(skill);
        activityLogService.log(user, "Skill Tracker", "Deleted", "Removed skill " + skillName);
    }

    @Override
    @Transactional(readOnly = true)
    public double getAverageProgress(Long userId) {
        List<Skill> skills = skillRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        if (skills.isEmpty()) {
            return 0.0;
        }
        return skills.stream()
                .mapToInt(Skill::getProgressPercentage)
                .average()
                .orElse(0.0);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Double> getCategoryAverageProgress(Long userId) {
        List<Skill> skills = skillRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        Map<SkillCategory, List<Integer>> grouped = new HashMap<>();
        for (Skill skill : skills) {
            grouped.computeIfAbsent(skill.getCategory(), key -> new ArrayList<>())
                    .add(skill.getProgressPercentage());
        }

        Map<String, Double> result = new LinkedHashMap<>();
        for (SkillCategory category : SkillCategory.values()) {
            List<Integer> values = grouped.get(category);
            if (values != null && !values.isEmpty()) {
                double avg = values.stream().mapToInt(Integer::intValue).average().orElse(0.0);
                result.put(category.getDisplayName(), Math.round(avg * 10.0) / 10.0);
            }
        }
        return result;
    }

    private Skill requireOwnedSkill(Long userId, Long skillId) {
        return skillRepository.findByIdAndUserId(skillId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill record not found or access denied."));
    }

    private void applyDto(Skill skill, SkillDto dto) {
        int clampedProgress = Math.max(0, Math.min(100, dto.getProgressPercentage()));
        skill.setName(dto.getName().trim());
        skill.setCategory(dto.getCategory());
        skill.setProficiencyLevel(dto.getProficiencyLevel());
        skill.setProgressPercentage(clampedProgress);
        skill.setLearningStatus(dto.getLearningStatus());
        skill.setTargetProficiency(dto.getTargetProficiency());
        skill.setNotes(dto.getNotes());
    }

    private SkillDto toDto(Skill skill) {
        SkillDto dto = new SkillDto();
        dto.setId(skill.getId());
        dto.setName(skill.getName());
        dto.setCategory(skill.getCategory());
        dto.setProficiencyLevel(skill.getProficiencyLevel());
        dto.setProgressPercentage(skill.getProgressPercentage());
        dto.setLearningStatus(skill.getLearningStatus());
        dto.setTargetProficiency(skill.getTargetProficiency());
        dto.setNotes(skill.getNotes());
        return dto;
    }
}
