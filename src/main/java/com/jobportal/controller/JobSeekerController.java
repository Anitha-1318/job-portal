package com.jobportal.controller;

import com.jobportal.dto.ApplicationSubmitDto;
import com.jobportal.dto.JobAlertDto;
import com.jobportal.dto.JobSeekerProfileDto;
import com.jobportal.entity.AlertFrequency;
import com.jobportal.entity.Application;
import com.jobportal.entity.JobSeekerProfile;
import com.jobportal.entity.JobType;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.FileStorageException;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/seeker")
public class JobSeekerController {

    private final JobSeekerProfileService profileService;
    private final ApplicationService applicationService;
    private final SavedJobService savedJobService;
    private final JobAlertService jobAlertService;
    private final AnalyticsService analyticsService;
    private final JobService jobService;

    public JobSeekerController(JobSeekerProfileService profileService,
                               ApplicationService applicationService,
                               SavedJobService savedJobService,
                               JobAlertService jobAlertService,
                               AnalyticsService analyticsService,
                               JobService jobService) {
        this.profileService = profileService;
        this.applicationService = applicationService;
        this.savedJobService = savedJobService;
        this.jobAlertService = jobAlertService;
        this.analyticsService = analyticsService;
        this.jobService = jobService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Long userId = currentUser.getId();
        model.addAttribute("profile", profileService.getOrCreateByUserId(userId));
        model.addAttribute("stats", analyticsService.getJobSeekerStats(userId));
        model.addAttribute("recentApplications", applicationService.getRecentJobSeekerApplications(userId));
        model.addAttribute("recommendedJobs", jobService.getFeaturedActiveJobs());
        return "seeker/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        JobSeekerProfile profile = profileService.getOrCreateByUserId(currentUser.getId());
        JobSeekerProfileDto dto = new JobSeekerProfileDto();
        dto.setFirstName(profile.getUser().getFirstName());
        dto.setLastName(profile.getUser().getLastName());
        dto.setPhone(profile.getUser().getPhone());
        dto.setHeadline(profile.getHeadline());
        dto.setSummary(profile.getSummary());
        dto.setSkills(profile.getSkills());
        dto.setExperience(profile.getExperience());
        dto.setEducation(profile.getEducation());
        dto.setCertifications(profile.getCertifications());
        dto.setLocation(profile.getLocation());
        dto.setExpectedSalary(profile.getExpectedSalary());
        dto.setIsOpenToWork(profile.getIsOpenToWork());

        model.addAttribute("profile", profile);
        model.addAttribute("profileDto", dto);
        return "seeker/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @Valid @ModelAttribute("profileDto") JobSeekerProfileDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("profile", profileService.getOrCreateByUserId(currentUser.getId()));
            return "seeker/profile";
        }
        profileService.updateProfile(currentUser.getId(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        return "redirect:/seeker/profile";
    }

    @PostMapping("/profile/resume")
    public String uploadResume(@AuthenticationPrincipal CustomUserDetails currentUser,
                               @RequestParam("resumeFile") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        try {
            profileService.uploadResume(currentUser.getId(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Resume uploaded successfully.");
        } catch (FileStorageException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/seeker/profile";
    }

    @PostMapping("/profile/avatar")
    public String uploadAvatar(@AuthenticationPrincipal CustomUserDetails currentUser,
                               @RequestParam("avatarFile") MultipartFile file,
                               RedirectAttributes redirectAttributes) {
        try {
            profileService.uploadProfileImage(currentUser.getId(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Profile photo updated.");
        } catch (FileStorageException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/seeker/profile";
    }

    @PostMapping("/jobs/{jobId}/apply")
    public String applyForJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @PathVariable Long jobId,
                              @Valid @ModelAttribute ApplicationSubmitDto dto,
                              RedirectAttributes redirectAttributes) {
        try {
            applicationService.applyForJob(currentUser.getId(), jobId, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Application submitted successfully!");
        } catch (DuplicateResourceException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/jobs/" + jobId;
    }

    @PostMapping("/jobs/{jobId}/save")
    public String toggleSaveJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @PathVariable Long jobId,
                                RedirectAttributes redirectAttributes) {
        boolean saved = savedJobService.toggleSaveJob(currentUser.getId(), jobId);
        redirectAttributes.addFlashAttribute("successMessage",
                saved ? "Job saved to your bookmarks." : "Job removed from saved jobs.");
        return "redirect:/jobs/" + jobId;
    }

    @PostMapping("/api/jobs/{jobId}/save")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleSaveJobAjax(@AuthenticationPrincipal CustomUserDetails currentUser,
                                                                   @PathVariable Long jobId) {
        boolean saved = savedJobService.toggleSaveJob(currentUser.getId(), jobId);
        return ResponseEntity.ok(Map.of("saved", saved));
    }

    @GetMapping("/applications")
    public String applications(@AuthenticationPrincipal CustomUserDetails currentUser,
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
        model.addAttribute("applicationsPage",
                applicationService.getJobSeekerApplications(currentUser.getId(), PageRequest.of(page, 10)));
        return "seeker/applications";
    }

    @GetMapping("/applications/{id}")
    public String applicationDetail(@AuthenticationPrincipal CustomUserDetails currentUser,
                                    @PathVariable Long id,
                                    Model model) {
        Application application = applicationService.getApplicationForJobSeeker(currentUser.getId(), id);
        model.addAttribute("jobApplication", application);
        return "seeker/application-detail";
    }

    @GetMapping("/saved-jobs")
    public String savedJobs(@AuthenticationPrincipal CustomUserDetails currentUser,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        model.addAttribute("savedJobsPage",
                savedJobService.getSavedJobs(currentUser.getId(), PageRequest.of(page, 9)));
        return "seeker/saved-jobs";
    }

    @PostMapping("/saved-jobs/{jobId}/remove")
    public String removeSavedJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                                 @PathVariable Long jobId,
                                 RedirectAttributes redirectAttributes) {
        savedJobService.unsaveJob(currentUser.getId(), jobId);
        redirectAttributes.addFlashAttribute("successMessage", "Removed from saved jobs.");
        return "redirect:/seeker/saved-jobs";
    }

    @GetMapping("/alerts")
    public String alertsPage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        model.addAttribute("alerts", jobAlertService.getUserAlerts(currentUser.getId()));
        model.addAttribute("alertDto", new JobAlertDto());
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("frequencies", AlertFrequency.values());
        return "seeker/alerts";
    }

    @PostMapping("/alerts")
    public String createAlert(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @Valid @ModelAttribute("alertDto") JobAlertDto dto,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alerts", jobAlertService.getUserAlerts(currentUser.getId()));
            model.addAttribute("jobTypes", JobType.values());
            model.addAttribute("frequencies", AlertFrequency.values());
            return "seeker/alerts";
        }
        jobAlertService.createAlert(currentUser.getId(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Job alert created.");
        return "redirect:/seeker/alerts";
    }

    @PostMapping("/alerts/{id}/toggle")
    public String toggleAlert(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        jobAlertService.toggleAlert(currentUser.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Job alert status updated.");
        return "redirect:/seeker/alerts";
    }

    @PostMapping("/alerts/{id}/delete")
    public String deleteAlert(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        jobAlertService.deleteAlert(currentUser.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Job alert deleted.");
        return "redirect:/seeker/alerts";
    }
}
