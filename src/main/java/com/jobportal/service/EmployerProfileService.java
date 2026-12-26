package com.jobportal.service;

import com.jobportal.dto.EmployerProfileDto;
import com.jobportal.entity.EmployerProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface EmployerProfileService {

    EmployerProfile getOrCreateByUserId(Long userId);

    EmployerProfile getById(Long id);

    EmployerProfile updateProfile(Long userId, EmployerProfileDto dto);

    EmployerProfile uploadCompanyLogo(Long userId, MultipartFile file);

    Page<EmployerProfile> searchEmployers(String keyword, Boolean verified, Pageable pageable);

    EmployerProfile toggleVerification(Long employerId);
}
