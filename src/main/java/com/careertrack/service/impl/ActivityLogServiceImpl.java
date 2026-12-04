package com.careertrack.service.impl;

import com.careertrack.entity.ActivityLog;
import com.careertrack.entity.User;
import com.careertrack.repository.ActivityLogRepository;
import com.careertrack.service.ActivityLogService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogServiceImpl(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Override
    @Transactional
    public void log(User user, String module, String action, String description) {
        ActivityLog entry = new ActivityLog(user, module, action, description);
        activityLogRepository.save(entry);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityLog> getRecentActivities(Long userId) {
        return activityLogRepository.findTop8ByUserIdOrderByCreatedAtDesc(userId);
    }
}
