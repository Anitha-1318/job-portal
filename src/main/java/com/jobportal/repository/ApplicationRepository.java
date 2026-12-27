package com.jobportal.repository;

import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    @Override
    @EntityGraph(attributePaths = {"job", "job.employer", "job.employer.user", "jobSeeker", "jobSeeker.user", "user"})
    Optional<Application> findById(Long id);

    @Query("""
            SELECT a FROM Application a
            JOIN FETCH a.job j
            JOIN FETCH j.employer e
            JOIN FETCH e.user
            LEFT JOIN FETCH a.jobSeeker js
            LEFT JOIN FETCH js.user
            LEFT JOIN FETCH a.user
            WHERE a.id = :id
            """)
    Optional<Application> findDetailedById(@Param("id") Long id);

    Optional<Application> findByJobIdAndJobSeekerId(Long jobId, Long jobSeekerId);

    boolean existsByJobIdAndJobSeekerId(Long jobId, Long jobSeekerId);

    @EntityGraph(attributePaths = {"job", "job.employer"})
    Page<Application> findByUserIdOrderByAppliedAtDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "job.employer"})
    List<Application> findTop5ByUserIdOrderByAppliedAtDesc(Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, ApplicationStatus status);

    @EntityGraph(attributePaths = {"job", "jobSeeker", "user"})
    Page<Application> findByJobIdOrderByAppliedAtDesc(Long jobId, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "jobSeeker", "user"})
    Page<Application> findByJobEmployerIdOrderByAppliedAtDesc(Long employerId, Pageable pageable);

    @EntityGraph(attributePaths = {"job", "user"})
    List<Application> findTop5ByJobEmployerIdOrderByAppliedAtDesc(Long employerId);

    long countByJobEmployerId(Long employerId);

    long countByJobEmployerIdAndStatus(Long employerId, ApplicationStatus status);

    long countByStatus(ApplicationStatus status);

    @EntityGraph(attributePaths = {"job", "jobSeeker", "user"})
    @Query("""
            SELECT a FROM Application a
            JOIN a.job j
            JOIN a.user u
            WHERE j.employer.id = :employerId
              AND (:jobId IS NULL OR j.id = :jobId)
              AND (:status IS NULL OR a.status = :status)
            ORDER BY a.appliedAt DESC
            """)
    Page<Application> findEmployerApplications(@Param("employerId") Long employerId,
                                               @Param("jobId") Long jobId,
                                               @Param("status") ApplicationStatus status,
                                               Pageable pageable);

    @EntityGraph(attributePaths = {"job", "job.employer", "user"})
    @Query("""
            SELECT a FROM Application a
            JOIN a.job j
            JOIN a.user u
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR a.status = :status)
            ORDER BY a.appliedAt DESC
            """)
    Page<Application> adminSearchApplications(@Param("keyword") String keyword,
                                              @Param("status") ApplicationStatus status,
                                              Pageable pageable);
}
