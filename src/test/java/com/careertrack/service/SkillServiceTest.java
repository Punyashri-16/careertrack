package com.careertrack.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.careertrack.dto.SkillDto;
import com.careertrack.entity.LearningStatus;
import com.careertrack.entity.ProficiencyLevel;
import com.careertrack.entity.Skill;
import com.careertrack.entity.SkillCategory;
import com.careertrack.entity.User;
import com.careertrack.repository.SkillRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.impl.SkillServiceImpl;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private SkillRepository skillRepository;
    @Mock
    private ActivityLogService activityLogService;

    private SkillServiceImpl skillService;
    private User student;

    @BeforeEach
    void setUp() {
        skillService = new SkillServiceImpl(userRepository, skillRepository, activityLogService);
        student = new User();
        student.setId(5L);
        student.setFullName("Kavya");
    }

    @Test
    void createSkill_clampsProgressBetweenZeroAndHundred() {
        when(userRepository.findById(5L)).thenReturn(Optional.of(student));
        when(skillRepository.save(any(Skill.class))).thenAnswer(inv -> inv.getArgument(0));

        SkillDto dto = new SkillDto();
        dto.setName("Java 17");
        dto.setCategory(SkillCategory.PROGRAMMING_LANGUAGES);
        dto.setProficiencyLevel(ProficiencyLevel.INTERMEDIATE);
        dto.setTargetProficiency(ProficiencyLevel.ADVANCED);
        dto.setLearningStatus(LearningStatus.IN_PROGRESS);
        dto.setProgressPercentage(135);

        Skill saved = skillService.createSkill(5L, dto);

        assertThat(saved.getProgressPercentage()).isEqualTo(100);
        verify(activityLogService).log(eq(student), eq("Skill Tracker"), eq("Added"), any(String.class));
    }

    @Test
    void getCategoryAverageProgress_groupsByCategoryAccurately() {
        Skill s1 = new Skill();
        s1.setCategory(SkillCategory.DATABASES);
        s1.setProgressPercentage(60);

        Skill s2 = new Skill();
        s2.setCategory(SkillCategory.DATABASES);
        s2.setProgressPercentage(80);

        Skill s3 = new Skill();
        s3.setCategory(SkillCategory.FRAMEWORKS);
        s3.setProgressPercentage(50);

        when(skillRepository.findByUserIdOrderByUpdatedAtDesc(5L)).thenReturn(List.of(s1, s2, s3));

        Map<String, Double> averages = skillService.getCategoryAverageProgress(5L);

        assertThat(averages.get("Databases")).isEqualTo(70.0);
        assertThat(averages.get("Frameworks")).isEqualTo(50.0);
    }
}
