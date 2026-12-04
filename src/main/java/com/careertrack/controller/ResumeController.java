package com.careertrack.controller;

import com.careertrack.entity.Resume;
import com.careertrack.exception.FileStorageException;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.ResumeService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final SecurityUtils securityUtils;

    public ResumeController(ResumeService resumeService, SecurityUtils securityUtils) {
        this.resumeService = resumeService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String listResumes(Model model) {
        Long userId = securityUtils.getCurrentUserId();
        List<Resume> resumes = resumeService.getUserResumes(userId);
        model.addAttribute("resumes", resumes);
        model.addAttribute("presetLabels", List.of("General", "Java Developer", "Full Stack", "AI/ML", "Internship"));
        model.addAttribute("activePage", "resumes");
        return "resumes/index";
    }

    @PostMapping("/upload")
    public String uploadResume(@RequestParam("file") MultipartFile file,
                               @RequestParam(defaultValue = "General") String label,
                               @RequestParam(defaultValue = "false") boolean makePrimary,
                               RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        try {
            resumeService.uploadResume(userId, file, label, makePrimary);
            redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded securely.");
        } catch (FileStorageException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/resumes";
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) {
        Long userId = securityUtils.getCurrentUserId();
        Resume metadata = resumeService.getResumeMetadata(userId, id);
        Resource resource = resumeService.loadResumeAsResource(userId, id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(metadata.getOriginalFilename(), StandardCharsets.UTF_8)
                .build());

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }

    @PostMapping("/{id}/primary")
    public String setPrimary(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        resumeService.setPrimaryResume(userId, id);
        redirectAttributes.addFlashAttribute("successMessage", "Primary resume updated.");
        return "redirect:/resumes";
    }

    @PostMapping("/{id}/delete")
    public String deleteResume(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        resumeService.deleteResume(userId, id);
        redirectAttributes.addFlashAttribute("successMessage", "Resume deleted.");
        return "redirect:/resumes";
    }
}
