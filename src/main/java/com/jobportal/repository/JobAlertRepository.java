package com.jobportal.repository;

import com.jobportal.entity.AlertFrequency;
import com.jobportal.entity.JobAlert;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobAlertRepository extends JpaRepository<JobAlert, Long> {

    List<JobAlert> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<JobAlert> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndIsActiveTrue(Long userId);

    @EntityGraph(attributePaths = {"user"})
    List<JobAlert> findByIsActiveTrueAndFrequency(AlertFrequency frequency);
}
