package com.jobportal.service.impl;

import com.jobportal.dto.EmployerProfileDto;
import com.jobportal.entity.EmployerProfile;
import com.jobportal.entity.User;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.EmployerProfileRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.EmployerProfileService;
import com.jobportal.util.FileUploadUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class EmployerProfileServiceImpl implements EmployerProfileService {

    private final EmployerProfileRepository employerProfileRepository;
    private final UserRepository userRepository;
    private final FileUploadUtil fileUploadUtil;

    public EmployerProfileServiceImpl(EmployerProfileRepository employerProfileRepository,
                                      UserRepository userRepository,
                                      FileUploadUtil fileUploadUtil) {
        this.employerProfileRepository = employerProfileRepository;
        this.userRepository = userRepository;
        this.fileUploadUtil = fileUploadUtil;
    }

    @Override
    public EmployerProfile getOrCreateByUserId(Long userId) {
        return employerProfileRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            EmployerProfile profile = new EmployerProfile();
            profile.setUser(user);
            profile.setCompanyName(user.getFullName() + " Company");
            profile.setIsVerified(false);
            return employerProfileRepository.save(profile);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public EmployerProfile getById(Long id) {
        return employerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employer profile not found with ID: " + id));
    }

    @Override
    public EmployerProfile updateProfile(Long userId, EmployerProfileDto dto) {
        EmployerProfile profile = getOrCreateByUserId(userId);
        User user = profile.getUser();
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setPhone(dto.getPhone() != null ? dto.getPhone().trim() : null);
        userRepository.save(user);

        profile.setCompanyName(dto.getCompanyName().trim());
        profile.setCompanyDescription(dto.getCompanyDescription());
        profile.setCompanyWebsite(dto.getCompanyWebsite());
        profile.setIndustry(dto.getIndustry());
        profile.setCompanySize(dto.getCompanySize());
        profile.setLocation(dto.getLocation());

        return employerProfileRepository.save(profile);
    }

    @Override
    public EmployerProfile uploadCompanyLogo(Long userId, MultipartFile file) {
        EmployerProfile profile = getOrCreateByUserId(userId);
        String oldLogo = profile.getCompanyLogo();
        String newLogo = fileUploadUtil.storeImage(file, "logos", userId);
        profile.setCompanyLogo(newLogo);
        EmployerProfile saved = employerProfileRepository.save(profile);
        if (oldLogo != null && !oldLogo.equals(newLogo)) {
            fileUploadUtil.deleteIfExists(oldLogo);
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployerProfile> searchEmployers(String keyword, Boolean verified, Pageable pageable) {
        return employerProfileRepository.searchEmployers(keyword, verified, pageable);
    }

    @Override
    public EmployerProfile toggleVerification(Long employerId) {
        EmployerProfile profile = getById(employerId);
        profile.setIsVerified(!Boolean.TRUE.equals(profile.getIsVerified()));
        return employerProfileRepository.save(profile);
    }
}
