package com.jobportal.service;

import com.jobportal.dto.JobFormDto;
import com.jobportal.entity.EmployerProfile;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobStatus;
import com.jobportal.entity.User;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.JobRepository;
import com.jobportal.service.impl.JobServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private EmployerProfileService employerProfileService;

    @InjectMocks
    private JobServiceImpl jobService;

    private User employerUser;
    private EmployerProfile employerProfile;
    private Job existingJob;

    @BeforeEach
    void setUp() {
        employerUser = new User();
        employerUser.setId(5L);

        employerProfile = new EmployerProfile();
        employerProfile.setId(15L);
        employerProfile.setCompanyName("Acme Corp");
        employerProfile.setUser(employerUser);

        existingJob = new Job();
        existingJob.setId(100L);
        existingJob.setTitle("Java Engineer");
        existingJob.setEmployer(employerProfile);
        existingJob.setStatus(JobStatus.ACTIVE);
    }

    @Test
    void createJob_rejectsInvalidSalaryRange() {
        when(employerProfileService.getOrCreateByUserId(5L)).thenReturn(employerProfile);
        JobFormDto dto = new JobFormDto();
        dto.setTitle("Backend Dev");
        dto.setDescription("Build APIs");
        dto.setLocation("Remote");
        dto.setSalaryMin(new BigDecimal("120000"));
        dto.setSalaryMax(new BigDecimal("80000"));

        assertThrows(IllegalArgumentException.class, () -> jobService.createJob(5L, dto));
        verify(jobRepository, never()).save(any());
    }

    @Test
    void deleteJob_rejectsNonOwnerEmployer() {
        when(jobRepository.findById(100L)).thenReturn(Optional.of(existingJob));

        assertThrows(UnauthorizedActionException.class, () -> jobService.deleteJob(999L, 100L));
        verify(jobRepository, never()).delete(any());
    }

    @Test
    void closeJob_updatesStatusForOwner() {
        when(jobRepository.findById(100L)).thenReturn(Optional.of(existingJob));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> inv.getArgument(0));

        jobService.closeJob(5L, 100L);

        assertEquals(JobStatus.CLOSED, existingJob.getStatus());
        verify(jobRepository, times(1)).save(existingJob);
    }
}
