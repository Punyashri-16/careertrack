package com.careertrack.service.impl;

import com.careertrack.config.StorageProperties;
import com.careertrack.entity.Resume;
import com.careertrack.entity.User;
import com.careertrack.exception.FileStorageException;
import com.careertrack.exception.ResourceNotFoundException;
import com.careertrack.repository.ResumeRepository;
import com.careertrack.repository.UserRepository;
import com.careertrack.service.ActivityLogService;
import com.careertrack.service.ResumeService;
import com.careertrack.validation.PdfFileValidator;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ResumeServiceImpl extends BaseUserOwnedService implements ResumeService {

    private final ResumeRepository resumeRepository;
    private final PdfFileValidator pdfFileValidator;
    private final StorageProperties storageProperties;
    private final ActivityLogService activityLogService;

    public ResumeServiceImpl(UserRepository userRepository,
                             ResumeRepository resumeRepository,
                             PdfFileValidator pdfFileValidator,
                             StorageProperties storageProperties,
                             ActivityLogService activityLogService) {
        super(userRepository);
        this.resumeRepository = resumeRepository;
        this.pdfFileValidator = pdfFileValidator;
        this.storageProperties = storageProperties;
        this.activityLogService = activityLogService;
    }

    @Override
    @Transactional
    public Resume uploadResume(Long userId, MultipartFile file, String label, boolean makePrimary) {
        pdfFileValidator.validate(file, storageProperties.getMaxBytes());
        User user = requireUser(userId);

        String cleanOriginalName = sanitizeOriginalFilename(file.getOriginalFilename());
        String cleanLabel = (label != null && !label.isBlank()) ? label.trim() : "General";
        String storedFilename = UUID.randomUUID() + ".pdf";

        Path rootLocation = getRootLocation();
        Path destination = resolveSafePath(rootLocation, storedFilename);

        try {
            Files.createDirectories(rootLocation);
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new FileStorageException("Failed to store resume file safely on disk.", ex);
        }

        List<Resume> existing = resumeRepository.findByUserIdOrderByPrimaryResumeDescUploadedAtDesc(userId);
        boolean shouldBePrimary = makePrimary || existing.isEmpty();
        if (shouldBePrimary) {
            clearPrimaryFlags(existing);
        }

        Resume resume = new Resume();
        resume.setUser(user);
        resume.setOriginalFilename(cleanOriginalName);
        resume.setStoredFilename(storedFilename);
        resume.setLabel(cleanLabel);
        resume.setContentType("application/pdf");
        resume.setFileSize(file.getSize());
        resume.setPrimaryResume(shouldBePrimary);
        resume.setUploadedAt(LocalDateTime.now());

        Resume saved = resumeRepository.save(resume);
        activityLogService.log(user, "Resume Manager", "Uploaded",
                "Uploaded resume \"" + saved.getLabel() + "\" (" + saved.getOriginalFilename() + ")");
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Resume> getUserResumes(Long userId) {
        return resumeRepository.findByUserIdOrderByPrimaryResumeDescUploadedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Resume getResumeMetadata(Long userId, Long resumeId) {
        return requireOwnedResume(userId, resumeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource loadResumeAsResource(Long userId, Long resumeId) {
        Resume resume = requireOwnedResume(userId, resumeId);
        Path filePath = resolveSafePath(getRootLocation(), resume.getStoredFilename());
        if (!Files.exists(filePath) || !Files.isReadable(filePath)) {
            throw new ResourceNotFoundException("Stored resume file could not be found on server.");
        }
        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Resume file is not readable.");
            }
            return resource;
        } catch (MalformedURLException ex) {
            throw new FileStorageException("Invalid file path for resume download.", ex);
        }
    }

    @Override
    @Transactional
    public void setPrimaryResume(Long userId, Long resumeId) {
        Resume target = requireOwnedResume(userId, resumeId);
        List<Resume> resumes = resumeRepository.findByUserIdOrderByPrimaryResumeDescUploadedAtDesc(userId);
        clearPrimaryFlags(resumes);
        target.setPrimaryResume(true);
        resumeRepository.save(target);
        activityLogService.log(target.getUser(), "Resume Manager", "Primary Updated",
                "Set \"" + target.getLabel() + "\" as primary resume");
    }

    @Override
    @Transactional
    public void deleteResume(Long userId, Long resumeId) {
        Resume target = requireOwnedResume(userId, resumeId);
        boolean wasPrimary = target.isPrimaryResume();
        String label = target.getLabel();
        User user = target.getUser();

        Path filePath = resolveSafePath(getRootLocation(), target.getStoredFilename());
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new FileStorageException("Failed to remove resume file from storage.", ex);
        }

        resumeRepository.delete(target);

        if (wasPrimary) {
            List<Resume> remaining = resumeRepository.findByUserIdOrderByPrimaryResumeDescUploadedAtDesc(userId);
            if (!remaining.isEmpty()) {
                Resume nextPrimary = remaining.get(0);
                nextPrimary.setPrimaryResume(true);
                resumeRepository.save(nextPrimary);
            }
        }
        activityLogService.log(user, "Resume Manager", "Deleted", "Deleted resume \"" + label + "\"");
    }

    private Resume requireOwnedResume(Long userId, Long resumeId) {
        return resumeRepository.findByIdAndUserId(resumeId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found or access denied."));
    }

    private void clearPrimaryFlags(List<Resume> resumes) {
        for (Resume item : resumes) {
            if (item.isPrimaryResume()) {
                item.setPrimaryResume(false);
                resumeRepository.save(item);
            }
        }
    }

    private Path getRootLocation() {
        return Paths.get(storageProperties.getDir()).toAbsolutePath().normalize();
    }

    private Path resolveSafePath(Path root, String filename) {
        Path resolved = root.resolve(filename).normalize();
        if (!resolved.startsWith(root)) {
            throw new FileStorageException("Invalid storage path detected (path traversal blocked).");
        }
        return resolved;
    }

    private String sanitizeOriginalFilename(String filename) {
        String cleaned = StringUtils.cleanPath(filename != null ? filename : "resume.pdf");
        int slashIndex = Math.max(cleaned.lastIndexOf('/'), cleaned.lastIndexOf('\\'));
        if (slashIndex >= 0) {
            cleaned = cleaned.substring(slashIndex + 1);
        }
        return cleaned.isBlank() ? "resume.pdf" : cleaned;
    }
}
