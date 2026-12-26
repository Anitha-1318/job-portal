package com.jobportal.service.impl;

import com.jobportal.dto.JobSeekerProfileDto;
import com.jobportal.entity.EmployerProfile;
import com.jobportal.entity.JobSeekerProfile;
import com.jobportal.entity.User;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.EmployerProfileRepository;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.JobSeekerProfileService;
import com.jobportal.util.FileUploadUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class JobSeekerProfileServiceImpl implements JobSeekerProfileService {

    private final JobSeekerProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final EmployerProfileRepository employerProfileRepository;
    private final ApplicationRepository applicationRepository;
    private final FileUploadUtil fileUploadUtil;

    public JobSeekerProfileServiceImpl(JobSeekerProfileRepository profileRepository,
                                       UserRepository userRepository,
                                       EmployerProfileRepository employerProfileRepository,
                                       ApplicationRepository applicationRepository,
                                       FileUploadUtil fileUploadUtil) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.employerProfileRepository = employerProfileRepository;
        this.applicationRepository = applicationRepository;
        this.fileUploadUtil = fileUploadUtil;
    }

    @Override
    public JobSeekerProfile getOrCreateByUserId(Long userId) {
        return profileRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            JobSeekerProfile profile = new JobSeekerProfile();
            profile.setUser(user);
            profile.setIsOpenToWork(true);
            return profileRepository.save(profile);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public JobSeekerProfile getById(Long profileId) {
        return profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    @Override
    public JobSeekerProfile updateProfile(Long userId, JobSeekerProfileDto dto) {
        JobSeekerProfile profile = getOrCreateByUserId(userId);
        User user = profile.getUser();
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        userRepository.save(user);

        profile.setHeadline(dto.getHeadline());
        profile.setSummary(dto.getSummary());
        profile.setSkills(dto.getSkills());
        profile.setExperience(dto.getExperience());
        profile.setEducation(dto.getEducation());
        profile.setCertifications(dto.getCertifications());
        profile.setLocation(dto.getLocation());
        profile.setExpectedSalary(dto.getExpectedSalary());
        profile.setIsOpenToWork(Boolean.TRUE.equals(dto.getIsOpenToWork()));

        return profileRepository.save(profile);
    }

    @Override
    public JobSeekerProfile uploadResume(Long userId, MultipartFile file) {
        JobSeekerProfile profile = getOrCreateByUserId(userId);
        String oldResume = profile.getResumeUrl();
        String newResume = fileUploadUtil.storeResume(file, userId);
        profile.setResumeUrl(newResume);
        JobSeekerProfile saved = profileRepository.save(profile);
        if (oldResume != null && !oldResume.equals(newResume)) {
            fileUploadUtil.deleteIfExists(oldResume);
        }
        return saved;
    }

    @Override
    public JobSeekerProfile uploadProfileImage(Long userId, MultipartFile file) {
        JobSeekerProfile profile = getOrCreateByUserId(userId);
        String oldImage = profile.getProfileImage();
        String newImage = fileUploadUtil.storeImage(file, "avatars", userId);
        profile.setProfileImage(newImage);
        JobSeekerProfile saved = profileRepository.save(profile);
        if (oldImage != null && !oldImage.equals(newImage)) {
            fileUploadUtil.deleteIfExists(oldImage);
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<JobSeekerProfile> searchCandidates(String keyword, String location, boolean openToWorkOnly, Pageable pageable) {
        return profileRepository.searchCandidates(keyword, location, openToWorkOnly, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canEmployerViewCandidate(Long employerUserId, Long candidateProfileId) {
        JobSeekerProfile candidate = getById(candidateProfileId);
        if (!Boolean.TRUE.equals(candidate.getUser().getIsActive())) {
            return false;
        }
        if (Boolean.TRUE.equals(candidate.getIsOpenToWork())) {
            return true;
        }
        EmployerProfile employer = employerProfileRepository.findByUserId(employerUserId).orElse(null);
        if (employer == null) {
            return false;
        }
        return applicationRepository.findByJobEmployerIdOrderByAppliedAtDesc(employer.getId(), Pageable.unpaged())
                .stream()
                .anyMatch(app -> app.getJobSeeker().getId().equals(candidateProfileId));
    }
}
