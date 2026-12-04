package com.careertrack.controller;

import com.careertrack.dto.JobApplicationDto;
import com.careertrack.entity.ApplicationStatus;
import com.careertrack.entity.JobApplication;
import com.careertrack.entity.JobType;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.JobApplicationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/jobs")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;
    private final SecurityUtils securityUtils;

    public JobApplicationController(JobApplicationService jobApplicationService, SecurityUtils securityUtils) {
        this.jobApplicationService = jobApplicationService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String listJobs(@RequestParam(required = false) String search,
                           @RequestParam(required = false) ApplicationStatus status,
                           @RequestParam(defaultValue = "desc") String sortDir,
                           Model model) {
        Long userId = securityUtils.getCurrentUserId();
        List<JobApplication> applications = jobApplicationService.getApplications(userId, search, status, sortDir);
        Map<ApplicationStatus, Long> statusStats = jobApplicationService.getStatusStatistics(userId);

        model.addAttribute("applications", applications);
        model.addAttribute("statusStats", statusStats);
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedStatus", status);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("activePage", "jobs");
        return "jobs/list";
    }

    @GetMapping("/new")
    public String newJobForm(Model model) {
        model.addAttribute("jobDto", new JobApplicationDto());
        populateFormEnums(model);
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "jobs");
        return "jobs/form";
    }

    @PostMapping
    public String createJob(@Valid @ModelAttribute("jobDto") JobApplicationDto jobDto,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormEnums(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "jobs");
            return "jobs/form";
        }
        Long userId = securityUtils.getCurrentUserId();
        jobApplicationService.createApplication(userId, jobDto);
        redirectAttributes.addFlashAttribute("successMessage", "Job application added successfully.");
        return "redirect:/jobs";
    }

    @GetMapping("/{id}/edit")
    public String editJobForm(@PathVariable Long id, Model model) {
        Long userId = securityUtils.getCurrentUserId();
        JobApplicationDto dto = jobApplicationService.getApplicationDto(userId, id);
        model.addAttribute("jobDto", dto);
        populateFormEnums(model);
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "jobs");
        return "jobs/form";
    }

    @PostMapping("/{id}")
    public String updateJob(@PathVariable Long id,
                            @Valid @ModelAttribute("jobDto") JobApplicationDto jobDto,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            jobDto.setId(id);
            populateFormEnums(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "jobs");
            return "jobs/form";
        }
        Long userId = securityUtils.getCurrentUserId();
        jobApplicationService.updateApplication(userId, id, jobDto);
        redirectAttributes.addFlashAttribute("successMessage", "Job application updated successfully.");
        return "redirect:/jobs";
    }

    @PostMapping("/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        jobApplicationService.deleteApplication(userId, id);
        redirectAttributes.addFlashAttribute("successMessage", "Job application deleted.");
        return "redirect:/jobs";
    }

    private void populateFormEnums(Model model) {
        model.addAttribute("statuses", ApplicationStatus.values());
        model.addAttribute("jobTypes", JobType.values());
    }
}
