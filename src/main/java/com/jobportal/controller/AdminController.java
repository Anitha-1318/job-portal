package com.jobportal.controller;

import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.JobStatus;
import com.jobportal.entity.Role;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AnalyticsService analyticsService;
    private final UserService userService;
    private final EmployerProfileService employerProfileService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public AdminController(AnalyticsService analyticsService,
                           UserService userService,
                           EmployerProfileService employerProfileService,
                           JobService jobService,
                           ApplicationService applicationService) {
        this.analyticsService = analyticsService;
        this.userService = userService;
        this.employerProfileService = employerProfileService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("stats", analyticsService.getPlatformStats());
        model.addAttribute("recentUsers", userService.searchUsers(null, null, null, PageRequest.of(0, 5)).getContent());
        model.addAttribute("recentJobs", jobService.adminSearchJobs(null, null, PageRequest.of(0, 5)).getContent());
        model.addAttribute("recentApplications", applicationService.adminSearchApplications(null, null, PageRequest.of(0, 5)).getContent());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Role role,
                              @RequestParam(required = false) Boolean isActive,
                              @RequestParam(defaultValue = "0") int page,
                              Model model) {
        model.addAttribute("usersPage", userService.searchUsers(keyword, role, isActive, PageRequest.of(page, 12)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedRole", role);
        model.addAttribute("selectedActive", isActive);
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle-active")
    public String toggleUserActive(@AuthenticationPrincipal CustomUserDetails currentUser,
                                   @PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        try {
            var updated = userService.toggleUserActive(id, currentUser.getId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account for " + updated.getUsername() + " is now " + (Boolean.TRUE.equals(updated.getIsActive()) ? "Active" : "Deactivated") + ".");
        } catch (UnauthorizedActionException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/employers")
    public String manageEmployers(@RequestParam(required = false) String keyword,
                                  @RequestParam(required = false) Boolean verified,
                                  @RequestParam(defaultValue = "0") int page,
                                  Model model) {
        model.addAttribute("employersPage", employerProfileService.searchEmployers(keyword, verified, PageRequest.of(page, 10)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedVerified", verified);
        return "admin/employers";
    }

    @PostMapping("/employers/{id}/toggle-verify")
    public String toggleEmployerVerification(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        var updated = employerProfileService.toggleVerification(id);
        redirectAttributes.addFlashAttribute("successMessage",
                updated.getCompanyName() + " verification status: " + (Boolean.TRUE.equals(updated.getIsVerified()) ? "Verified" : "Unverified") + ".");
        return "redirect:/admin/employers";
    }

    @GetMapping("/jobs")
    public String manageJobs(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) JobStatus status,
                             @RequestParam(defaultValue = "0") int page,
                             Model model) {
        model.addAttribute("jobsPage", jobService.adminSearchJobs(keyword, status, PageRequest.of(page, 12)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", JobStatus.values());
        return "admin/jobs";
    }

    @PostMapping("/jobs/{id}/status")
    public String updateJobStatus(@PathVariable Long id,
                                  @RequestParam JobStatus status,
                                  RedirectAttributes redirectAttributes) {
        jobService.adminUpdateJobStatus(id, status);
        redirectAttributes.addFlashAttribute("successMessage", "Job status updated to " + status.getDisplayName() + ".");
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/{id}/delete")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        jobService.adminDeleteJob(id);
        redirectAttributes.addFlashAttribute("successMessage", "Job posting removed.");
        return "redirect:/admin/jobs";
    }

    @GetMapping("/applications")
    public String monitorApplications(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) ApplicationStatus status,
                                      @RequestParam(defaultValue = "0") int page,
                                      Model model) {
        model.addAttribute("applicationsPage",
                applicationService.adminSearchApplications(keyword, status, PageRequest.of(page, 12)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", ApplicationStatus.values());
        return "admin/applications";
    }

    @GetMapping("/analytics")
    public String analytics(Model model) {
        model.addAttribute("stats", analyticsService.getPlatformStats());
        return "admin/analytics";
    }
}
