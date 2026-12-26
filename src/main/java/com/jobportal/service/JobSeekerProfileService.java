package com.jobportal.service;

import com.jobportal.dto.JobSeekerProfileDto;
import com.jobportal.entity.JobSeekerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface JobSeekerProfileService {

    JobSeekerProfile getOrCreateByUserId(Long userId);

    JobSeekerProfile getById(Long profileId);

    JobSeekerProfile updateProfile(Long userId, JobSeekerProfileDto dto);

    JobSeekerProfile uploadResume(Long userId, MultipartFile file);

    JobSeekerProfile uploadProfileImage(Long userId, MultipartFile file);

    Page<JobSeekerProfile> searchCandidates(String keyword, String location, boolean openToWorkOnly, Pageable pageable);

    boolean canEmployerViewCandidate(Long employerUserId, Long candidateProfileId);
}
