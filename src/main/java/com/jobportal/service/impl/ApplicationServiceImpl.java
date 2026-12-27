package com.jobportal.service.impl;

import com.jobportal.dto.ApplicationStatusUpdateDto;
import com.jobportal.dto.ApplicationSubmitDto;
import com.jobportal.entity.*;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.EmailService;
import com.jobportal.service.EmployerProfileService;
import com.jobportal.service.JobSeekerProfileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final JobSeekerProfileService jobSeekerProfileService;
    private final EmployerProfileService employerProfileService;
    private final EmailService emailService;

    public ApplicationServiceImpl(ApplicationRepository applicationRepository,
                                  JobRepository jobRepository,
                                  JobSeekerProfileService jobSeekerProfileService,
                                  EmployerProfileService employerProfileService,
                                  EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.jobSeekerProfileService = jobSeekerProfileService;
        this.employerProfileService = employerProfileService;
        this.emailService = emailService;
    }

    @Override
    public Application applyForJob(Long jobSeekerUserId, Long jobId, ApplicationSubmitDto dto) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        if (job.getStatus() != JobStatus.ACTIVE || job.isExpired()) {
            throw new IllegalArgumentException("This job posting is no longer accepting applications.");
        }

        JobSeekerProfile profile = jobSeekerProfileService.getOrCreateByUserId(jobSeekerUserId);
        if (applicationRepository.existsByJobIdAndJobSeekerId(jobId, profile.getId())) {
            throw new DuplicateResourceException("You have already applied for this job.");
        }

        Application application = new Application();
        application.setJob(job);
        application.setJobSeeker(profile);
        application.setUser(profile.getUser());
        application.setStatus(ApplicationStatus.PENDING);
        application.setCoverLetter(dto != null ? dto.getCoverLetter() : null);
        application.setResumeUrl(profile.getResumeUrl());
        application.setNotes("[" + LocalDateTime.now().format(TS_FMT) + "] Application submitted (PENDING).");

        Application saved = applicationRepository.save(application);
        job.setApplicationsCount((job.getApplicationsCount() == null ? 0 : job.getApplicationsCount()) + 1);
        jobRepository.save(job);

        emailService.sendApplicationSubmittedEmail(saved);
        emailService.sendNewApplicantNotificationToEmployer(saved);

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasApplied(Long jobSeekerUserId, Long jobId) {
        JobSeekerProfile profile = jobSeekerProfileService.getOrCreateByUserId(jobSeekerUserId);
        return applicationRepository.existsByJobIdAndJobSeekerId(jobId, profile.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Application> getJobSeekerApplications(Long userId, Pageable pageable) {
        return applicationRepository.findByUserIdOrderByAppliedAtDesc(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> getRecentJobSeekerApplications(Long userId) {
        return applicationRepository.findTop5ByUserIdOrderByAppliedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Application getApplicationForJobSeeker(Long userId, Long applicationId) {
        Application application = getById(applicationId);
        if (!application.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to view this application.");
        }
        return application;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Application> getEmployerApplications(Long employerUserId, Long jobId, ApplicationStatus status, Pageable pageable) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(employerUserId);
        return applicationRepository.findEmployerApplications(employer.getId(), jobId, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Application> getRecentEmployerApplications(Long employerUserId) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(employerUserId);
        return applicationRepository.findTop5ByJobEmployerIdOrderByAppliedAtDesc(employer.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Application getApplicationForEmployer(Long employerUserId, Long applicationId) {
        Application application = getById(applicationId);
        if (!application.getJob().getEmployer().getUser().getId().equals(employerUserId)) {
            throw new UnauthorizedActionException("You are not authorized to view this applicant.");
        }
        if (application.getJobSeeker() == null && application.getUser() != null) {
            JobSeekerProfile profile = jobSeekerProfileService.getOrCreateByUserId(application.getUser().getId());
            application.setJobSeeker(profile);
        }
        return application;
    }

    @Override
    public Application updateApplicationStatus(Long employerUserId, Long applicationId, ApplicationStatusUpdateDto dto) {
        Application application = getApplicationForEmployer(employerUserId, applicationId);
        ApplicationStatus previous = application.getStatus();
        application.setStatus(dto.getStatus());

        StringBuilder history = new StringBuilder();
        if (application.getNotes() != null && !application.getNotes().isBlank()) {
            history.append(application.getNotes()).append("\n");
        }
        history.append("[").append(LocalDateTime.now().format(TS_FMT)).append("] Status changed: ")
                .append(previous).append(" -> ").append(dto.getStatus());
        if (dto.getNotes() != null && !dto.getNotes().isBlank()) {
            history.append(" | Note: ").append(dto.getNotes().trim());
        }
        application.setNotes(history.toString());

        Application saved = applicationRepository.save(application);
        if (previous != dto.getStatus()) {
            emailService.sendApplicationStatusChangedEmail(saved);
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Application> adminSearchApplications(String keyword, ApplicationStatus status, Pageable pageable) {
        return applicationRepository.adminSearchApplications(keyword, status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Application getById(Long applicationId) {
        return applicationRepository.findDetailedById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));
    }
}
