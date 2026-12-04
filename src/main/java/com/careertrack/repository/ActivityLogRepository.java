package com.careertrack.repository;

import com.careertrack.entity.ActivityLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findTop8ByUserIdOrderByCreatedAtDesc(Long userId);
}
