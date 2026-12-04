package com.careertrack.controller;

import com.careertrack.dto.SkillDto;
import com.careertrack.entity.LearningStatus;
import com.careertrack.entity.ProficiencyLevel;
import com.careertrack.entity.Skill;
import com.careertrack.entity.SkillCategory;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.SkillService;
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
@RequestMapping("/skills")
public class SkillController {

    private final SkillService skillService;
    private final SecurityUtils securityUtils;

    public SkillController(SkillService skillService, SecurityUtils securityUtils) {
        this.skillService = skillService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String listSkills(@RequestParam(required = false) SkillCategory category, Model model) {
        Long userId = securityUtils.getCurrentUserId();
        List<Skill> skills = skillService.getUserSkills(userId, category);
        double averageProgress = Math.round(skillService.getAverageProgress(userId) * 10.0) / 10.0;
        Map<String, Double> categoryProgress = skillService.getCategoryAverageProgress(userId);

        model.addAttribute("skills", skills);
        model.addAttribute("categories", SkillCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("averageProgress", averageProgress);
        model.addAttribute("categoryProgress", categoryProgress);
        model.addAttribute("activePage", "skills");
        return "skills/list";
    }

    @GetMapping("/new")
    public String newSkillForm(Model model) {
        model.addAttribute("skillDto", new SkillDto());
        populateFormEnums(model);
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "skills");
        return "skills/form";
    }

    @PostMapping
    public String createSkill(@Valid @ModelAttribute("skillDto") SkillDto skillDto,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormEnums(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "skills");
            return "skills/form";
        }
        Long userId = securityUtils.getCurrentUserId();
        skillService.createSkill(userId, skillDto);
        redirectAttributes.addFlashAttribute("successMessage", "Skill added to your tracker.");
        return "redirect:/skills";
    }

    @GetMapping("/{id}/edit")
    public String editSkillForm(@PathVariable Long id, Model model) {
        Long userId = securityUtils.getCurrentUserId();
        SkillDto dto = skillService.getSkillDto(userId, id);
        model.addAttribute("skillDto", dto);
        populateFormEnums(model);
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "skills");
        return "skills/form";
    }

    @PostMapping("/{id}")
    public String updateSkill(@PathVariable Long id,
                              @Valid @ModelAttribute("skillDto") SkillDto skillDto,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            skillDto.setId(id);
            populateFormEnums(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "skills");
            return "skills/form";
        }
        Long userId = securityUtils.getCurrentUserId();
        skillService.updateSkill(userId, id, skillDto);
        redirectAttributes.addFlashAttribute("successMessage", "Skill progress updated.");
        return "redirect:/skills";
    }

    @PostMapping("/{id}/delete")
    public String deleteSkill(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long userId = securityUtils.getCurrentUserId();
        skillService.deleteSkill(userId, id);
        redirectAttributes.addFlashAttribute("successMessage", "Skill removed from your tracker.");
        return "redirect:/skills";
    }

    private void populateFormEnums(Model model) {
        model.addAttribute("categories", SkillCategory.values());
        model.addAttribute("proficiencies", ProficiencyLevel.values());
        model.addAttribute("learningStatuses", LearningStatus.values());
    }
}
