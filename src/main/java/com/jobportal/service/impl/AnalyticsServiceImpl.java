package com.jobportal.service.impl;

import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.JobStatus;
import com.jobportal.entity.Role;
import com.jobportal.repository.*;
import com.jobportal.service.AnalyticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements AnalyticsService {

    private final UserRepository userRepository;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final SavedJobRepository savedJobRepository;
    private final JobAlertRepository jobAlertRepository;

    public AnalyticsServiceImpl(UserRepository userRepository,
                                JobSeekerProfileRepository jobSeekerProfileRepository,
                                EmployerProfileRepository employerProfileRepository,
                                JobRepository jobRepository,
                                ApplicationRepository applicationRepository,
                                SavedJobRepository savedJobRepository,
                                JobAlertRepository jobAlertRepository) {
        this.userRepository = userRepository;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.employerProfileRepository = employerProfileRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.savedJobRepository = savedJobRepository;
        this.jobAlertRepository = jobAlertRepository;
    }

    @Override
    public Map<String, Object> getJobSeekerStats(Long userId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalApplications", applicationRepository.countByUserId(userId));
        stats.put("pendingApplications", applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.PENDING));
        stats.put("shortlistedApplications", applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.SHORTLISTED));
        stats.put("hiredApplications", applicationRepository.countByUserIdAndStatus(userId, ApplicationStatus.HIRED));
        stats.put("savedJobsCount", savedJobRepository.countByUserId(userId));
        stats.put("activeAlertsCount", jobAlertRepository.countByUserIdAndIsActiveTrue(userId));
        return stats;
    }

    @Override
    public Map<String, Object> getEmployerStats(Long employerId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalJobs", jobRepository.countByEmployerId(employerId));
        stats.put("activeJobs", jobRepository.countByEmployerIdAndStatus(employerId, JobStatus.ACTIVE));
        stats.put("closedJobs", jobRepository.countByEmployerIdAndStatus(employerId, JobStatus.CLOSED));
        stats.put("draftJobs", jobRepository.countByEmployerIdAndStatus(employerId, JobStatus.DRAFT));
        stats.put("totalViews", jobRepository.sumViewsByEmployerId(employerId));
        stats.put("totalApplications", applicationRepository.countByJobEmployerId(employerId));
        stats.put("pendingApplications", applicationRepository.countByJobEmployerIdAndStatus(employerId, ApplicationStatus.PENDING));
        stats.put("reviewedApplications", applicationRepository.countByJobEmployerIdAndStatus(employerId, ApplicationStatus.REVIEWED));
        stats.put("shortlistedApplications", applicationRepository.countByJobEmployerIdAndStatus(employerId, ApplicationStatus.SHORTLISTED));
        stats.put("rejectedApplications", applicationRepository.countByJobEmployerIdAndStatus(employerId, ApplicationStatus.REJECTED));
        stats.put("hiredApplications", applicationRepository.countByJobEmployerIdAndStatus(employerId, ApplicationStatus.HIRED));
        return stats;
    }

    @Override
    public Map<String, Object> getPlatformStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByIsActive(true));
        stats.put("jobSeekersCount", userRepository.countByRole(Role.JOB_SEEKER));
        stats.put("employersCount", userRepository.countByRole(Role.EMPLOYER));
        stats.put("verifiedEmployersCount", employerProfileRepository.countByIsVerifiedTrue());
        stats.put("pendingVerificationCount", employerProfileRepository.countByIsVerifiedFalse());
        stats.put("totalJobs", jobRepository.count());
        stats.put("activeJobs", jobRepository.countByStatus(JobStatus.ACTIVE));
        stats.put("closedJobs", jobRepository.countByStatus(JobStatus.CLOSED));
        stats.put("totalApplications", applicationRepository.count());
        stats.put("pendingApplications", applicationRepository.countByStatus(ApplicationStatus.PENDING));
        stats.put("shortlistedApplications", applicationRepository.countByStatus(ApplicationStatus.SHORTLISTED));
        stats.put("hiredApplications", applicationRepository.countByStatus(ApplicationStatus.HIRED));
        stats.put("openToWorkCount", jobSeekerProfileRepository.countByIsOpenToWorkTrue());
        return stats;
    }
}
