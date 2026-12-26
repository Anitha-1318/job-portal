package com.jobportal.repository;

import com.jobportal.entity.ExperienceLevel;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobStatus;
import com.jobportal.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    @Override
    @EntityGraph(attributePaths = {"employer", "employer.user"})
    Optional<Job> findById(Long id);

    @EntityGraph(attributePaths = {"employer"})
    Page<Job> findByEmployerIdOrderByCreatedAtDesc(Long employerId, Pageable pageable);

    @EntityGraph(attributePaths = {"employer"})
    List<Job> findByEmployerIdOrderByCreatedAtDesc(Long employerId);

    long countByEmployerId(Long employerId);

    long countByEmployerIdAndStatus(Long employerId, JobStatus status);

    long countByStatus(JobStatus status);

    @Query("SELECT COALESCE(SUM(j.views), 0) FROM Job j WHERE j.employer.id = :employerId")
    long sumViewsByEmployerId(@Param("employerId") Long employerId);

    @Query("SELECT COALESCE(SUM(j.applicationsCount), 0) FROM Job j WHERE j.employer.id = :employerId")
    long sumApplicationsCountByEmployerId(@Param("employerId") Long employerId);

    @EntityGraph(attributePaths = {"employer"})
    @Query("""
            SELECT j FROM Job j
            JOIN j.employer e
            WHERE j.status = :status
              AND (j.expiresAt IS NULL OR j.expiresAt > :now)
              AND (:keyword IS NULL OR :keyword = '' OR
                   LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(j.requirements) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(e.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location IS NULL OR :location = '' OR
                   LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:jobType IS NULL OR j.jobType = :jobType)
              AND (:experienceLevel IS NULL OR j.experienceLevel = :experienceLevel)
              AND (:minSalary IS NULL OR j.salaryMax IS NULL OR j.salaryMax >= :minSalary)
            ORDER BY j.createdAt DESC
            """)
    Page<Job> searchActiveJobs(@Param("status") JobStatus status,
                               @Param("now") LocalDateTime now,
                               @Param("keyword") String keyword,
                               @Param("location") String location,
                               @Param("jobType") JobType jobType,
                               @Param("experienceLevel") ExperienceLevel experienceLevel,
                               @Param("minSalary") BigDecimal minSalary,
                               Pageable pageable);

    @EntityGraph(attributePaths = {"employer"})
    @Query("""
            SELECT j FROM Job j
            JOIN j.employer e
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(e.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(j.location) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR j.status = :status)
            ORDER BY j.createdAt DESC
            """)
    Page<Job> adminSearchJobs(@Param("keyword") String keyword,
                              @Param("status") JobStatus status,
                              Pageable pageable);

    @EntityGraph(attributePaths = {"employer"})
    List<Job> findTop6ByStatusAndExpiresAtAfterOrStatusAndExpiresAtIsNullOrderByCreatedAtDesc(
            JobStatus status1, LocalDateTime now, JobStatus status2);

    @Modifying
    @Query("UPDATE Job j SET j.status = com.jobportal.entity.JobStatus.CLOSED WHERE j.status = com.jobportal.entity.JobStatus.ACTIVE AND j.expiresAt IS NOT NULL AND j.expiresAt < :now")
    int closeExpiredJobs(@Param("now") LocalDateTime now);

    @EntityGraph(attributePaths = {"employer"})
    @Query("""
            SELECT j FROM Job j
            WHERE j.status = com.jobportal.entity.JobStatus.ACTIVE
              AND (j.expiresAt IS NULL OR j.expiresAt > :now)
              AND j.createdAt >= :since
              AND (:keywords IS NULL OR :keywords = '' OR
                   LOWER(j.title) LIKE LOWER(CONCAT('%', :keywords, '%')) OR
                   LOWER(j.description) LIKE LOWER(CONCAT('%', :keywords, '%')))
              AND (:location IS NULL OR :location = '' OR
                   LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:jobType IS NULL OR j.jobType = :jobType)
            ORDER BY j.createdAt DESC
            """)
    List<Job> findMatchingJobsForAlert(@Param("now") LocalDateTime now,
                                       @Param("since") LocalDateTime since,
                                       @Param("keywords") String keywords,
                                       @Param("location") String location,
                                       @Param("jobType") JobType jobType);
}
