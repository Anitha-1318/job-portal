package com.jobportal.controller;

import com.jobportal.dto.ApplicationStatusUpdateDto;
import com.jobportal.dto.EmployerProfileDto;
import com.jobportal.dto.JobFormDto;
import com.jobportal.entity.*;
import com.jobportal.exception.FileStorageException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    private final EmployerProfileService employerProfileService;
    private final JobService jobService;
    private final ApplicationService applicationService;
    private final JobSeekerProfileService jobSeekerProfileService;
    private final AnalyticsService analyticsService;

    public EmployerController(EmployerProfileService employerProfileService,
                              JobService jobService,
                              ApplicationService applicationService,
                              JobSeekerProfileService jobSeekerProfileService,
                              AnalyticsService analyticsService) {
        this.employerProfileService = employerProfileService;
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.jobSeekerProfileService = jobSeekerProfileService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(currentUser.getId());
        model.addAttribute("employer", employer);
        model.addAttribute("stats", analyticsService.getEmployerStats(employer.getId()));
        model.addAttribute("recentApplications", applicationService.getRecentEmployerApplications(currentUser.getId()));
        model.addAttribute("recentJobs", jobService.getEmployerJobs(employer.getId(), PageRequest.of(0, 5)).getContent());
        return "employer/dashboard";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        EmployerProfile profile = employerProfileService.getOrCreateByUserId(currentUser.getId());
        EmployerProfileDto dto = new EmployerProfileDto();
        dto.setFirstName(profile.getUser().getFirstName());
        dto.setLastName(profile.getUser().getLastName());
        dto.setPhone(profile.getUser().getPhone());
        dto.setCompanyName(profile.getCompanyName());
        dto.setCompanyDescription(profile.getCompanyDescription());
        dto.setCompanyWebsite(profile.getCompanyWebsite());
        dto.setIndustry(profile.getIndustry());
        dto.setCompanySize(profile.getCompanySize());
        dto.setLocation(profile.getLocation());

        model.addAttribute("employer", profile);
        model.addAttribute("profileDto", dto);
        return "employer/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @Valid @ModelAttribute("profileDto") EmployerProfileDto dto,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employer", employerProfileService.getOrCreateByUserId(currentUser.getId()));
            return "employer/profile";
        }
        employerProfileService.updateProfile(currentUser.getId(), dto);
        redirectAttributes.addFlashAttribute("successMessage", "Company profile updated successfully.");
        return "redirect:/employer/profile";
    }

    @PostMapping("/profile/logo")
    public String uploadLogo(@AuthenticationPrincipal CustomUserDetails currentUser,
                             @RequestParam("logoFile") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        try {
            employerProfileService.uploadCompanyLogo(currentUser.getId(), file);
            redirectAttributes.addFlashAttribute("successMessage", "Company logo updated.");
        } catch (FileStorageException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/employer/profile";
    }

    @GetMapping("/jobs")
    public String manageJobs(@AuthenticationPrincipal CustomUserDetails currentUser,
                             @RequestParam(defaultValue = "0") int page,
                             Model model) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(currentUser.getId());
        model.addAttribute("jobsPage", jobService.getEmployerJobs(employer.getId(), PageRequest.of(page, 10)));
        return "employer/jobs";
    }

    @GetMapping("/jobs/new")
    public String newJobForm(Model model) {
        model.addAttribute("jobForm", new JobFormDto());
        addJobFormOptions(model);
        return "employer/job-form";
    }

    @PostMapping("/jobs")
    public String createJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                            @Valid @ModelAttribute("jobForm") JobFormDto dto,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addJobFormOptions(model);
            return "employer/job-form";
        }
        try {
            jobService.createJob(currentUser.getId(), dto);
            redirectAttributes.addFlashAttribute("successMessage", "Job posting created successfully.");
            return "redirect:/employer/jobs";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            addJobFormOptions(model);
            return "employer/job-form";
        }
    }

    @GetMapping("/jobs/{id}/edit")
    public String editJobForm(@AuthenticationPrincipal CustomUserDetails currentUser,
                              @PathVariable Long id,
                              Model model) {
        Job job = jobService.getJobById(id);
        if (!job.getEmployer().getUser().getId().equals(currentUser.getId())) {
            throw new UnauthorizedActionException("You cannot edit another employer's job.");
        }
        JobFormDto dto = new JobFormDto();
        dto.setId(job.getId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setRequirements(job.getRequirements());
        dto.setResponsibilities(job.getResponsibilities());
        dto.setLocation(job.getLocation());
        dto.setJobType(job.getJobType());
        dto.setExperienceLevel(job.getExperienceLevel());
        dto.setSalaryMin(job.getSalaryMin());
        dto.setSalaryMax(job.getSalaryMax());
        dto.setCurrency(job.getCurrency());
        dto.setPositions(job.getPositions());
        dto.setStatus(job.getStatus());
        if (job.getExpiresAt() != null) {
            dto.setExpiresDate(job.getExpiresAt().toLocalDate());
        }

        model.addAttribute("jobForm", dto);
        addJobFormOptions(model);
        return "employer/job-form";
    }

    @PostMapping("/jobs/{id}")
    public String updateJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                            @PathVariable Long id,
                            @Valid @ModelAttribute("jobForm") JobFormDto dto,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            dto.setId(id);
            addJobFormOptions(model);
            return "employer/job-form";
        }
        try {
            jobService.updateJob(currentUser.getId(), id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Job posting updated successfully.");
            return "redirect:/employer/jobs";
        } catch (IllegalArgumentException ex) {
            dto.setId(id);
            model.addAttribute("errorMessage", ex.getMessage());
            addJobFormOptions(model);
            return "employer/job-form";
        }
    }

    @PostMapping("/jobs/{id}/close")
    public String closeJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                           @PathVariable Long id,
                           RedirectAttributes redirectAttributes) {
        jobService.closeJob(currentUser.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting closed.");
        return "redirect:/employer/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@AuthenticationPrincipal CustomUserDetails currentUser,
                            @PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        jobService.deleteJob(currentUser.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting deleted.");
        return "redirect:/employer/jobs";
    }

    @GetMapping("/applicants")
    public String listApplicants(@AuthenticationPrincipal CustomUserDetails currentUser,
                                 @RequestParam(required = false) Long jobId,
                                 @RequestParam(required = false) ApplicationStatus status,
                                 @RequestParam(defaultValue = "0") int page,
                                 Model model) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(currentUser.getId());
        model.addAttribute("applicationsPage",
                applicationService.getEmployerApplications(currentUser.getId(), jobId, status, PageRequest.of(page, 10)));
        model.addAttribute("employerJobs", jobService.getEmployerJobsList(employer.getId()));
        model.addAttribute("selectedJobId", jobId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "employer/applicants";
    }

    @GetMapping("/applicants/{id}")
    public String applicantDetail(@AuthenticationPrincipal CustomUserDetails currentUser,
                                  @PathVariable Long id,
                                  Model model) {
        Application application = applicationService.getApplicationForEmployer(currentUser.getId(), id);
        ApplicationStatusUpdateDto statusDto = new ApplicationStatusUpdateDto();
        statusDto.setStatus(application.getStatus());

        model.addAttribute("jobApplication", application);
        model.addAttribute("statusDto", statusDto);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "employer/applicant-detail";
    }

    @PostMapping("/applicants/{id}/status")
    public String updateApplicantStatus(@AuthenticationPrincipal CustomUserDetails currentUser,
                                        @PathVariable Long id,
                                        @Valid @ModelAttribute("statusDto") ApplicationStatusUpdateDto dto,
                                        RedirectAttributes redirectAttributes) {
        applicationService.updateApplicationStatus(currentUser.getId(), id, dto);
        redirectAttributes.addFlashAttribute("successMessage", "Application status updated to " + dto.getStatus().getDisplayName() + ".");
        return "redirect:/employer/applicants/" + id;
    }

    @GetMapping("/candidates")
    public String searchCandidates(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String location,
                                   @RequestParam(defaultValue = "true") boolean openToWorkOnly,
                                   @RequestParam(defaultValue = "0") int page,
                                   Model model) {
        model.addAttribute("candidatesPage",
                jobSeekerProfileService.searchCandidates(keyword, location, openToWorkOnly, PageRequest.of(page, 9)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("openToWorkOnly", openToWorkOnly);
        return "employer/candidates";
    }

    @GetMapping("/candidates/{id}")
    public String viewCandidate(@AuthenticationPrincipal CustomUserDetails currentUser,
                                @PathVariable Long id,
                                Model model) {
        if (!jobSeekerProfileService.canEmployerViewCandidate(currentUser.getId(), id)) {
            throw new UnauthorizedActionException("You are not authorized to view this candidate profile.");
        }
        model.addAttribute("candidate", jobSeekerProfileService.getById(id));
        return "employer/candidate-detail";
    }

    @GetMapping("/analytics")
    public String analytics(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        EmployerProfile employer = employerProfileService.getOrCreateByUserId(currentUser.getId());
        model.addAttribute("employer", employer);
        model.addAttribute("stats", analyticsService.getEmployerStats(employer.getId()));
        model.addAttribute("jobs", jobService.getEmployerJobsList(employer.getId()));
        return "employer/analytics";
    }

    private void addJobFormOptions(Model model) {
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
        model.addAttribute("jobStatuses", JobStatus.values());
    }
}
