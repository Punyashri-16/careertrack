package com.careertrack.service;

import com.careertrack.dto.JobApplicationDto;
import com.careertrack.entity.ApplicationStatus;
import com.careertrack.entity.JobApplication;
import java.util.List;
import java.util.Map;

public interface JobApplicationService {

    List<JobApplication> getApplications(Long userId, String search, ApplicationStatus status, String sortDir);

    JobApplicationDto getApplicationDto(Long userId, Long applicationId);

    JobApplication createApplication(Long userId, JobApplicationDto dto);

    JobApplication updateApplication(Long userId, Long applicationId, JobApplicationDto dto);

    void deleteApplication(Long userId, Long applicationId);

    Map<ApplicationStatus, Long> getStatusStatistics(Long userId);
}
