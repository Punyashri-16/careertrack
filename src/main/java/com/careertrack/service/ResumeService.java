package com.careertrack.service;

import com.careertrack.entity.Resume;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {

    Resume uploadResume(Long userId, MultipartFile file, String label, boolean makePrimary);

    List<Resume> getUserResumes(Long userId);

    Resume getResumeMetadata(Long userId, Long resumeId);

    Resource loadResumeAsResource(Long userId, Long resumeId);

    void setPrimaryResume(Long userId, Long resumeId);

    void deleteResume(Long userId, Long resumeId);
}
