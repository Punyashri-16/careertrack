package com.careertrack.controller;

import com.careertrack.dto.InterviewQuestionViewDto;
import com.careertrack.entity.InterviewCategory;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.InterviewService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/interview")
public class InterviewController {

    private final InterviewService interviewService;
    private final SecurityUtils securityUtils;

    public InterviewController(InterviewService interviewService, SecurityUtils securityUtils) {
        this.interviewService = interviewService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String interviewBank(@RequestParam(required = false) InterviewCategory category,
                                @RequestParam(required = false) String search,
                                @RequestParam(defaultValue = "all") String filter,
                                Model model) {
        Long userId = securityUtils.getCurrentUserId();
        List<InterviewQuestionViewDto> questions = interviewService.getQuestions(userId, category, search, filter);
        Map<String, Long> stats = interviewService.getProgressStats(userId);

        model.addAttribute("questions", questions);
        model.addAttribute("stats", stats);
        model.addAttribute("categories", InterviewCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("selectedFilter", filter);
        model.addAttribute("activePage", "interview");
        return "interview/index";
    }

    @PostMapping("/{id}/favorite")
    public Object toggleFavorite(@PathVariable Long id,
                                 @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
                                 @RequestParam(required = false) String redirectQuery) {
        Long userId = securityUtils.getCurrentUserId();
        boolean newState = interviewService.toggleFavorite(userId, id);
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return ResponseEntity.ok(Map.of("favorite", newState));
        }
        return "redirect:/interview" + (redirectQuery != null && !redirectQuery.isBlank() ? "?" + redirectQuery : "");
    }

    @PostMapping("/{id}/complete")
    public Object toggleCompleted(@PathVariable Long id,
                                  @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
                                  @RequestParam(required = false) String redirectQuery) {
        Long userId = securityUtils.getCurrentUserId();
        boolean newState = interviewService.toggleCompleted(userId, id);
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            Map<String, Long> stats = interviewService.getProgressStats(userId);
            return ResponseEntity.ok(Map.of("completed", newState, "stats", stats));
        }
        return "redirect:/interview" + (redirectQuery != null && !redirectQuery.isBlank() ? "?" + redirectQuery : "");
    }
}
