package com.careertrack.service;

import com.careertrack.dto.DashboardSummaryDto;

public interface DashboardService {

    DashboardSummaryDto buildDashboardSummary(Long userId);
}
