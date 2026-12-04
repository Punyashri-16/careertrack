package com.careertrack.controller;

import com.careertrack.dto.AptitudeQuestionViewDto;
import com.careertrack.dto.QuizResultDto;
import com.careertrack.dto.QuizSubmissionDto;
import com.careertrack.entity.AptitudeCategory;
import com.careertrack.entity.QuizAttempt;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.AptitudeService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/aptitude")
public class AptitudeController {

    private final AptitudeService aptitudeService;
    private final SecurityUtils securityUtils;

    public AptitudeController(AptitudeService aptitudeService, SecurityUtils securityUtils) {
        this.aptitudeService = aptitudeService;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    public String aptitudeHome(Model model) {
        Long userId = securityUtils.getCurrentUserId();
        Map<AptitudeCategory, Long> categoryCounts = aptitudeService.getCategoryQuestionCounts();
        List<QuizAttempt> attempts = aptitudeService.getAttemptHistory(userId);

        double avgScore = attempts.isEmpty()
                ? 0.0
                : Math.round(attempts.stream().mapToDouble(QuizAttempt::getScorePercentage).average().orElse(0.0) * 10.0) / 10.0;

        model.addAttribute("categories", AptitudeCategory.values());
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("attempts", attempts);
        model.addAttribute("averageScore", avgScore);
        model.addAttribute("activePage", "aptitude");
        return "aptitude/index";
    }

    @GetMapping("/quiz")
    public String startQuiz(@RequestParam AptitudeCategory category, Model model) {
        List<AptitudeQuestionViewDto> questions = aptitudeService.getQuestionsForQuiz(category);

        QuizSubmissionDto submissionDto = new QuizSubmissionDto();
        submissionDto.setCategory(category);
        List<Long> qIds = new ArrayList<>();
        for (AptitudeQuestionViewDto q : questions) {
            qIds.add(q.getId());
        }
        submissionDto.setQuestionIds(qIds);

        model.addAttribute("category", category);
        model.addAttribute("questions", questions);
        model.addAttribute("submission", submissionDto);
        model.addAttribute("durationSeconds", questions.size() * 60);
        model.addAttribute("activePage", "aptitude");
        return "aptitude/quiz";
    }

    @PostMapping("/submit")
    public String submitQuiz(@ModelAttribute("submission") QuizSubmissionDto submission) {
        Long userId = securityUtils.getCurrentUserId();
        QuizResultDto result = aptitudeService.submitQuiz(userId, submission);
        return "redirect:/aptitude/results/" + result.getAttemptId();
    }

    @GetMapping("/results/{attemptId}")
    public String viewResult(@PathVariable Long attemptId, Model model) {
        Long userId = securityUtils.getCurrentUserId();
        QuizResultDto result = aptitudeService.getAttemptResult(userId, attemptId);
        model.addAttribute("result", result);
        model.addAttribute("activePage", "aptitude");
        return "aptitude/result";
    }
}
