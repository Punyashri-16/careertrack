package com.careertrack.controller;

import com.careertrack.dto.DashboardSummaryDto;
import com.careertrack.security.SecurityUtils;
import com.careertrack.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final SecurityUtils securityUtils;

    public DashboardController(DashboardService dashboardService, SecurityUtils securityUtils) {
        this.dashboardService = dashboardService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long userId = securityUtils.getCurrentUserId();
        DashboardSummaryDto summary = dashboardService.buildDashboardSummary(userId);
        model.addAttribute("summary", summary);
        model.addAttribute("activePage", "dashboard");
        return "dashboard/index";
    }
}
