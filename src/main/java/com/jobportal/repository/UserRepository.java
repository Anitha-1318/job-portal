package com.jobportal.repository;

import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findByUsernameOrEmail(String username, String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    long countByRole(Role role);

    long countByIsActive(Boolean isActive);

    List<User> findByRoleOrderByCreatedAtDesc(Role role);

    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("""
            SELECT u FROM User u
            WHERE (:keyword IS NULL OR :keyword = '' OR
                   LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                   LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:role IS NULL OR u.role = :role)
              AND (:isActive IS NULL OR u.isActive = :isActive)
            ORDER BY u.createdAt DESC
            """)
    Page<User> searchUsers(@Param("keyword") String keyword,
                           @Param("role") Role role,
                           @Param("isActive") Boolean isActive,
                           Pageable pageable);
}
