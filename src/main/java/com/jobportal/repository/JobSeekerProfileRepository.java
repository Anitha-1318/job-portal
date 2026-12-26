package com.jobportal.repository;

import com.jobportal.entity.JobSeekerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JobSeekerProfileRepository extends JpaRepository<JobSeekerProfile, Long> {

    @Override
    @EntityGraph(attributePaths = {"user"})
    Optional<JobSeekerProfile> findById(Long id);

    @EntityGraph(attributePaths = {"user"})
    Optional<JobSeekerProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user"})
    Optional<JobSeekerProfile> findByUserUsername(String username);

    long countByIsOpenToWorkTrue();

    @EntityGraph(attributePaths = {"user"})
    @Query("""
            SELECT p FROM JobSeekerProfile p
            JOIN p.user u
            WHERE u.isActive = true
              AND (:keyword IS NULL OR :keyword = '' OR
                   LOWER(p.headline) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(p.skills) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(p.summary) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:location IS NULL OR :location = '' OR
                   LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:openToWorkOnly = false OR p.isOpenToWork = true)
            ORDER BY p.id DESC
            """)
    Page<JobSeekerProfile> searchCandidates(@Param("keyword") String keyword,
                                              @Param("location") String location,
                                              @Param("openToWorkOnly") boolean openToWorkOnly,
                                              Pageable pageable);
}
