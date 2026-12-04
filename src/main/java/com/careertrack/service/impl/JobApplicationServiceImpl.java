package com.careertrack.service.impl;

import com.careertrack.dto.JobApplicationDto;
import com.careertrack.entity.ApplicationStatus;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.User;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.JobApplicationRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.JobApplicationService;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobApplicationServiceImpl extends BaseUserOwnedService implements JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final ActivityLogService activityLogService;

    public JobApplicationServiceImpl(UserRepository userRepository,
                                     JobApplicationRepository jobApplicationRepository,
                                     ActivityLogService activityLogService) {
        super(userRepository);
        this.jobApplicationRepository = jobApplicationRepository;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobApplication> getApplications(Long userId,
                                                String search,
                                                ApplicationStatus status,
                                                String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, "applicationDate").and(Sort.by(Sort.Direction.DESC, "createdAt"));

        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        if (normalizedSearch == null && status == null) {
            return jobApplicationRepository.findByUserId(userId, sort);
        }
        return jobApplicationRepository.searchByUserAndFilters(userId, status, normalizedSearch, sort);
    }

    @Override
    @Transactional(readOnly = true)
    public JobApplicationDto getApplicationDto(Long userId, Long applicationId) {
        JobApplication entity = requireOwnedApplication(userId, applicationId);
        return toDto(entity);
    }

    @Override
    @Transactional
    public JobApplication createApplication(Long userId, JobApplicationDto dto) {
        User user = requireUser(userId);
        JobApplication entity = new JobApplication();
        entity.setUser(user);
        applyDto(entity, dto);

        JobApplication saved = jobApplicationRepository.save(entity);
        activityLogService.log(user, "Job Tracker", "Added",
                "Added application for " + saved.getJobRole() + " at " + saved.getCompanyName());
        return saved;
    }

    @Override
    @Transactional
    public JobApplication updateApplication(Long userId, Long applicationId, JobApplicationDto dto) {
        JobApplication entity = requireOwnedApplication(userId, applicationId);
        applyDto(entity, dto);

        JobApplication saved = jobApplicationRepository.save(entity);
        activityLogService.log(entity.getUser(), "Job Tracker", "Updated",
                "Updated " + saved.getCompanyName() + " (" + saved.getStatus().getDisplayName() + ")");
        return saved;
    }

    @Override
    @Transactional
    public void deleteApplication(Long userId, Long applicationId) {
        JobApplication entity = requireOwnedApplication(userId, applicationId);
        String company = entity.getCompanyName();
        User user = entity.getUser();
        jobApplicationRepository.delete(entity);
        activityLogService.log(user, "Job Tracker", "Deleted", "Removed application for " + company);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ApplicationStatus, Long> getStatusStatistics(Long userId) {
        Map<ApplicationStatus, Long> stats = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            stats.put(status, jobApplicationRepository.countByUserIdAndStatus(userId, status));
        }
        return stats;
    }

    private JobApplication requireOwnedApplication(Long userId, Long applicationId) {
        return jobApplicationRepository.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found or access denied."));
    }

    private void applyDto(JobApplication entity, JobApplicationDto dto) {
        entity.setCompanyName(dto.getCompanyName().trim());
        entity.setJobRole(dto.getJobRole().trim());
        entity.setJobDescription(dto.getJobDescription());
        entity.setApplicationDate(dto.getApplicationDate());
        entity.setApplicationDeadline(dto.getApplicationDeadline());
        entity.setJobType(dto.getJobType());
        entity.setStatus(dto.getStatus());
        entity.setInterviewDate(dto.getInterviewDate());
        entity.setJobUrl(dto.getJobUrl() != null ? dto.getJobUrl().trim() : null);
        entity.setNotes(dto.getNotes());
    }

    private JobApplicationDto toDto(JobApplication entity) {
        JobApplicationDto dto = new JobApplicationDto();
        dto.setId(entity.getId());
        dto.setCompanyName(entity.getCompanyName());
        dto.setJobRole(entity.getJobRole());
        dto.setJobDescription(entity.getJobDescription());
        dto.setApplicationDate(entity.getApplicationDate());
        dto.setApplicationDeadline(entity.getApplicationDeadline());
        dto.setJobType(entity.getJobType());
        dto.setStatus(entity.getStatus());
        dto.setInterviewDate(entity.getInterviewDate());
        dto.setJobUrl(entity.getJobUrl());
        dto.setNotes(entity.getNotes());
        return dto;
    }
}
