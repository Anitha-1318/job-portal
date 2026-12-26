package com.jobportal.service.impl;

import com.jobportal.dto.JobAlertDto;
import com.jobportal.entity.AlertFrequency;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobAlert;
import com.jobportal.entity.User;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.JobAlertRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.EmailService;
import com.jobportal.service.JobAlertService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class JobAlertServiceImpl implements JobAlertService {

    private final JobAlertRepository jobAlertRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final EmailService emailService;

    public JobAlertServiceImpl(JobAlertRepository jobAlertRepository,
                               UserRepository userRepository,
                               JobRepository jobRepository,
                               EmailService emailService) {
        this.jobAlertRepository = jobAlertRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.emailService = emailService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<JobAlert> getUserAlerts(Long userId) {
        return jobAlertRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public JobAlert createAlert(Long userId, JobAlertDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        JobAlert alert = new JobAlert();
        alert.setUser(user);
        alert.setKeywords(dto.getKeywords().trim());
        alert.setLocation(dto.getLocation() != null ? dto.getLocation().trim() : null);
        alert.setJobType(dto.getJobType());
        alert.setFrequency(dto.getFrequency() != null ? dto.getFrequency() : AlertFrequency.DAILY);
        alert.setIsActive(true);
        return jobAlertRepository.save(alert);
    }

    @Override
    public void toggleAlert(Long userId, Long alertId) {
        JobAlert alert = jobAlertRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job alert not found."));
        alert.setIsActive(!Boolean.TRUE.equals(alert.getIsActive()));
        jobAlertRepository.save(alert);
    }

    @Override
    public void deleteAlert(Long userId, Long alertId) {
        JobAlert alert = jobAlertRepository.findByIdAndUserId(alertId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job alert not found."));
        jobAlertRepository.delete(alert);
    }

    @Override
    @Transactional(readOnly = true)
    public int processAlertsForFrequency(AlertFrequency frequency) {
        List<JobAlert> alerts = jobAlertRepository.findByIsActiveTrueAndFrequency(frequency);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since = frequency == AlertFrequency.DAILY ? now.minusDays(1) : now.minusDays(7);
        int sentCount = 0;

        for (JobAlert alert : alerts) {
            List<Job> matchingJobs = jobRepository.findMatchingJobsForAlert(
                    now, since, alert.getKeywords(), alert.getLocation(), alert.getJobType());
            if (!matchingJobs.isEmpty()) {
                emailService.sendJobAlertDigestEmail(alert, matchingJobs);
                sentCount++;
            }
        }
        return sentCount;
    }
}
