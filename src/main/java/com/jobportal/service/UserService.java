package com.jobportal.service;

import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    User registerUser(RegisterRequest request);

    User findByUsernameOrEmail(String usernameOrEmail);

    User findById(Long id);

    Page<User> searchUsers(String keyword, Role role, Boolean isActive, Pageable pageable);

    User toggleUserActive(Long userId, Long currentAdminId);

    void createAdminIfNotExists(String username, String email, String rawPassword, String firstName, String lastName);
}
