package com.jobportal.service;

import com.jobportal.entity.SavedJob;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SavedJobService {

    boolean isJobSaved(Long userId, Long jobId);

    boolean toggleSaveJob(Long userId, Long jobId);

    void unsaveJob(Long userId, Long jobId);

    Page<SavedJob> getSavedJobs(Long userId, Pageable pageable);

    long countSavedJobs(Long userId);
}
