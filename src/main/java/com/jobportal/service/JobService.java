package com.jobportal.service;

import com.jobportal.dto.JobFormDto;
import com.jobportal.dto.JobSearchFilterDto;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface JobService {

    Page<Job> searchActiveJobs(JobSearchFilterDto filter, Pageable pageable);

    List<Job> getFeaturedActiveJobs();

    Job getJobById(Long id);

    Job getJobAndIncrementViews(Long id);

    Page<Job> getEmployerJobs(Long employerId, Pageable pageable);

    List<Job> getEmployerJobsList(Long employerId);

    Job createJob(Long employerUserId, JobFormDto dto);

    Job updateJob(Long employerUserId, Long jobId, JobFormDto dto);

    void closeJob(Long employerUserId, Long jobId);

    void deleteJob(Long employerUserId, Long jobId);

    Page<Job> adminSearchJobs(String keyword, JobStatus status, Pageable pageable);

    Job adminUpdateJobStatus(Long jobId, JobStatus status);

    void adminDeleteJob(Long jobId);

    int expireOldJobs();
}
