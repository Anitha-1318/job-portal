package com.jobportal.service.impl;

import com.jobportal.dto.JobFormDto;
import com.jobportal.dto.JobSearchFilterDto;
import com.jobportal.entity.EmployerProfile;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobStatus;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.JobRepository;
import com.jobportal.service.EmployerProfileService;
import com.jobportal.service.JobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final EmployerProfileService employerProfileService;

    public JobServiceImpl(JobRepository jobRepository, EmployerProfileService employerProfileService) {
        this.jobRepository = jobRepository;
        this.employerProfileService = employerProfileService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Job> searchActiveJobs(JobSearchFilterDto filter, Pageable pageable) {
        JobSearchFilterDto safe = filter != null ? filter : new JobSearchFilterDto();
        return jobRepository.searchActiveJobs(
                JobStatus.ACTIVE,
                LocalDateTime.now(),
                safe.getKeyword(),
                safe.getLocation(),
                safe.getJobType(),
                safe.getExperienceLevel(),
                safe.getMinSalary(),
                pageable
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Job> getFeaturedActiveJobs() {
        return jobRepository.findTop6ByStatusAndExpiresAtAfterOrStatusAndExpiresAtIsNullOrderByCreatedAtDesc(
                JobStatus.ACTIVE, LocalDateTime.now(), JobStatus.ACTIVE);
    }

    @Override
    @Transactional(readOnly = true)
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found with ID: " + id));
    }

    @Override
    public Job getJobAndIncrementViews(Long id) {
        Job job = getJobById(id);
        job.setViews((job.getViews() == null ? 0 : job.getViews()) + 1);
        return jobRepository.save(job);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Job> getEmployerJobs(Long employerId, Pageable pageable) {
        return jobRepository.findByEmployerIdOrderByCreatedAtDesc(employerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Job> getEmployerJobsList(Long employerId) {
        return jobRepository.findByEmployerIdOrderByCreatedAtDesc(employerId);
    }

    @Override
    public Job createJob(Long employerUserId, JobFormDto dto) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(employerUserId);
        validateSalaryRange(dto);

        Job job = new Job();
        mapDtoToEntity(dto, job);
        job.setEmployer(employer);
        job.setViews(0);
        job.setApplicationsCount(0);
        return jobRepository.save(job);
    }

    @Override
    public Job updateJob(Long employerUserId, Long jobId, JobFormDto dto) {
        Job job = getOwnedJob(employerUserId, jobId);
        validateSalaryRange(dto);
        mapDtoToEntity(dto, job);
        return jobRepository.save(job);
    }

    @Override
    public void closeJob(Long employerUserId, Long jobId) {
        Job job = getOwnedJob(employerUserId, jobId);
        job.setStatus(JobStatus.CLOSED);
        jobRepository.save(job);
    }

    @Override
    public void deleteJob(Long employerUserId, Long jobId) {
        Job job = getOwnedJob(employerUserId, jobId);
        jobRepository.delete(job);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Job> adminSearchJobs(String keyword, JobStatus status, Pageable pageable) {
        return jobRepository.adminSearchJobs(keyword, status, pageable);
    }

    @Override
    public Job adminUpdateJobStatus(Long jobId, JobStatus status) {
        Job job = getJobById(jobId);
        job.setStatus(status);
        return jobRepository.save(job);
    }

    @Override
    public void adminDeleteJob(Long jobId) {
        Job job = getJobById(jobId);
        jobRepository.delete(job);
    }

    @Override
    public int expireOldJobs() {
        return jobRepository.closeExpiredJobs(LocalDateTime.now());
    }

    private Job getOwnedJob(Long employerUserId, Long jobId) {
        Job job = getJobById(jobId);
        if (!job.getEmployer().getUser().getId().equals(employerUserId)) {
            throw new UnauthorizedActionException("You are not authorized to manage this job posting.");
        }
        return job;
    }

    private void validateSalaryRange(JobFormDto dto) {
        if (dto.getSalaryMin() != null && dto.getSalaryMax() != null
                && dto.getSalaryMin().compareTo(dto.getSalaryMax()) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot be greater than maximum salary.");
        }
    }

    private void mapDtoToEntity(JobFormDto dto, Job job) {
        job.setTitle(dto.getTitle().trim());
        job.setDescription(dto.getDescription());
        job.setRequirements(dto.getRequirements());
        job.setResponsibilities(dto.getResponsibilities());
        job.setLocation(dto.getLocation().trim());
        job.setJobType(dto.getJobType());
        job.setExperienceLevel(dto.getExperienceLevel());
        job.setSalaryMin(dto.getSalaryMin());
        job.setSalaryMax(dto.getSalaryMax());
        job.setCurrency(dto.getCurrency() != null && !dto.getCurrency().isBlank() ? dto.getCurrency().toUpperCase() : "USD");
        job.setPositions(dto.getPositions() != null ? dto.getPositions() : 1);
        job.setStatus(dto.getStatus() != null ? dto.getStatus() : JobStatus.ACTIVE);
        if (dto.getExpiresDate() != null) {
            job.setExpiresAt(dto.getExpiresDate().atTime(LocalTime.of(23, 59, 59)));
        } else {
            job.setExpiresAt(null);
        }
    }
}
