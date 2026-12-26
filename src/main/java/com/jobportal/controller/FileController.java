package com.jobportal.controller;

import com.jobportal.entity.JobSeekerProfile;
import com.jobportal.entity.Role;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.repository.JobSeekerProfileRepository;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.JobSeekerProfileService;
import com.jobportal.util.FileUploadUtil;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Authorized file download/preview endpoint for resumes, company logos, and
 * avatars.
 */
@Controller
@RequestMapping("/files")
public class FileController {

    private final FileUploadUtil fileUploadUtil;
    private final JobSeekerProfileRepository jobSeekerProfileRepository;
    private final JobSeekerProfileService jobSeekerProfileService;

    public FileController(FileUploadUtil fileUploadUtil,
            JobSeekerProfileRepository jobSeekerProfileRepository,
            JobSeekerProfileService jobSeekerProfileService) {
        this.fileUploadUtil = fileUploadUtil;
        this.jobSeekerProfileRepository = jobSeekerProfileRepository;
        this.jobSeekerProfileService = jobSeekerProfileService;
    }

    @GetMapping("/resumes/{filename:.+}")
    public ResponseEntity<Resource> downloadResume(@PathVariable String filename,
            @AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser == null) {
            throw new UnauthorizedActionException("Authentication is required.");
        }
        String relativePath = "resumes/" + filename;
        Long ownerUserId = extractOwnerId(filename);

        if (currentUser.getRole() == Role.JOB_SEEKER) {
            if (!currentUser.getId().equals(ownerUserId)) {
                throw new UnauthorizedActionException("You can only access your own resume.");
            }
        } else if (currentUser.getRole() == Role.EMPLOYER) {
            JobSeekerProfile candidate = jobSeekerProfileRepository.findByUserId(ownerUserId)
                    .orElseThrow(() -> new UnauthorizedActionException("Candidate profile not found."));
            if (!jobSeekerProfileService.canEmployerViewCandidate(currentUser.getId(), candidate.getId())) {
                throw new UnauthorizedActionException("You are not authorized to access this candidate's resume.");
            }
        }

        Resource resource = fileUploadUtil.loadAsResource(relativePath);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @GetMapping("/{folder:logos|avatars}/{filename:.+}")
    public ResponseEntity<Resource> viewImage(@PathVariable String folder,
            @PathVariable String filename) {
        Resource resource = fileUploadUtil.loadAsResource(folder + "/" + filename);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(resource);
    }

    private Long extractOwnerId(String filename) {
        int idx = filename.indexOf('_');
        if (idx <= 0) {
            throw new UnauthorizedActionException("Invalid file identifier.");
        }
        try {
            return Long.parseLong(filename.substring(0, idx));
        } catch (NumberFormatException ex) {
            throw new UnauthorizedActionException("Invalid file identifier.");
        }
    }
}
