package com.jobportal.repository;

import com.jobportal.entity.EmployerProfile;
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
public interface EmployerProfileRepository extends JpaRepository<EmployerProfile, Long> {

    @Override
    @EntityGraph(attributePaths = {"user"})
    Optional<EmployerProfile> findById(Long id);

    @EntityGraph(attributePaths = {"user"})
    Optional<EmployerProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"user"})
    Optional<EmployerProfile> findByUserUsername(String username);

    long countByIsVerifiedTrue();

    long countByIsVerifiedFalse();

    List<EmployerProfile> findByIsVerifiedOrderByIdDesc(Boolean isVerified);

    @EntityGraph(attributePaths = {"user"})
    @Query("""
            SELECT e FROM EmployerProfile e
            JOIN e.user u
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(e.companyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(e.industry) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(e.location) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:verified IS NULL OR e.isVerified = :verified)
            ORDER BY e.id DESC
            """)
    Page<EmployerProfile> searchEmployers(@Param("keyword") String keyword,
                                          @Param("verified") Boolean verified,
                                          Pageable pageable);
}
