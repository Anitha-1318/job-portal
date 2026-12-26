package com.jobportal.service;

import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.Role;
import com.jobportal.entity.User;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.EmployerProfileRepository;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private JobSeekerProfileRepository jobSeekerProfileRepository;
    @Mock
    private EmployerProfileRepository employerProfileRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private RegisterRequest seekerRequest;

    @BeforeEach
    void setUp() {
        seekerRequest = new RegisterRequest();
        seekerRequest.setUsername("jdoe");
        seekerRequest.setEmail("jdoe@example.com");
        seekerRequest.setPassword("secret123");
        seekerRequest.setConfirmPassword("secret123");
        seekerRequest.setFirstName("John");
        seekerRequest.setLastName("Doe");
        seekerRequest.setRole(Role.JOB_SEEKER);
    }

    @Test
    void registerUser_createsJobSeekerWithEncodedPassword() {
        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });

        User saved = userService.registerUser(seekerRequest);

        assertEquals("jdoe", saved.getUsername());
        assertEquals("$2a$10$encoded", saved.getPassword());
        assertEquals(Role.JOB_SEEKER, saved.getRole());
        verify(jobSeekerProfileRepository, times(1)).save(any());
        verify(employerProfileRepository, never()).save(any());
    }

    @Test
    void registerUser_rejectsPublicAdminRegistration() {
        seekerRequest.setRole(Role.ADMIN);
        assertThrows(UnauthorizedActionException.class, () -> userService.registerUser(seekerRequest));
    }

    @Test
    void registerUser_rejectsDuplicateUsername() {
        when(userRepository.existsByUsername("jdoe")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> userService.registerUser(seekerRequest));
    }

    @Test
    void toggleUserActive_preventsAdminSelfDeactivation() {
        assertThrows(UnauthorizedActionException.class, () -> userService.toggleUserActive(10L, 10L));
    }
}
