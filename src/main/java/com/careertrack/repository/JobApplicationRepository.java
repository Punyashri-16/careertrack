package com.careertrack.repository;

import com.careertrack.entity.ApplicationStatus;
import com.careertrack.entity.JobApplication;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    List<JobApplication> findByUserId(Long userId, Sort sort);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, ApplicationStatus status);

    @Query("""
            SELECT j FROM JobApplication j
            WHERE j.user.id = :userId
              AND (:status IS NULL OR j.status = :status)
              AND (:search IS NULL OR LOWER(j.companyName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(j.jobRole) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    List<JobApplication> searchByUserAndFilters(@Param("userId") Long userId,
                                                @Param("status") ApplicationStatus status,
                                                @Param("search") String search,
                                                Sort sort);
}
