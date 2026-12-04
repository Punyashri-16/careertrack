package com.careertrack.service;

import com.careertrack.entity.ActivityLog;
import com.careertrack.entity.User;
import java.util.List;

public interface ActivityLogService {

    void log(User user, String module, String action, String description);

    List<ActivityLog> getRecentActivities(Long userId);
}
