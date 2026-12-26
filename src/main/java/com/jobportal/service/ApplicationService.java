package com.jobportal.service;

import com.jobportal.dto.ApplicationStatusUpdateDto;
import com.jobportal.dto.ApplicationSubmitDto;
import com.jobportal.entity.Application;
import com.jobportal.entity.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ApplicationService {

    Application applyForJob(Long jobSeekerUserId, Long jobId, ApplicationSubmitDto dto);

    boolean hasApplied(Long jobSeekerUserId, Long jobId);

    Page<Application> getJobSeekerApplications(Long userId, Pageable pageable);

    List<Application> getRecentJobSeekerApplications(Long userId);

    Application getApplicationForJobSeeker(Long userId, Long applicationId);

    Page<Application> getEmployerApplications(Long employerUserId, Long jobId, ApplicationStatus status, Pageable pageable);

    List<Application> getRecentEmployerApplications(Long employerUserId);

    Application getApplicationForEmployer(Long employerUserId, Long applicationId);

    Application updateApplicationStatus(Long employerUserId, Long applicationId, ApplicationStatusUpdateDto dto);

    Page<Application> adminSearchApplications(String keyword, ApplicationStatus status, Pageable pageable);

    Application getById(Long applicationId);
}
