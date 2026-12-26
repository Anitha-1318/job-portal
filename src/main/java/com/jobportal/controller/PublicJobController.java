package com.jobportal.controller;

import com.jobportal.dto.JobSearchFilterDto;
import com.jobportal.entity.EmployerProfile;
import com.jobportal.entity.ExperienceLevel;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.entity.Role;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.EmployerProfileService;
import com.jobportal.service.JobService;
import com.jobportal.service.SavedJobService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicJobController {

    private final JobService jobService;
    private final EmployerProfileService employerProfileService;
    private final ApplicationService applicationService;
    private final SavedJobService savedJobService;

    public PublicJobController(JobService jobService,
                               EmployerProfileService employerProfileService,
                               ApplicationService applicationService,
                               SavedJobService savedJobService) {
        this.jobService = jobService;
        this.employerProfileService = employerProfileService;
        this.applicationService = applicationService;
        this.savedJobService = savedJobService;
    }

    @GetMapping("/jobs")
    public String listJobs(@ModelAttribute("filter") JobSearchFilterDto filter,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<Job> jobsPage = jobService.searchActiveJobs(filter, PageRequest.of(page, 9));
        model.addAttribute("jobsPage", jobsPage);
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("experienceLevels", ExperienceLevel.values());
        return "jobs/list";
    }

    @GetMapping("/jobs/{id}")
    public String jobDetail(@PathVariable Long id,
                            @AuthenticationPrincipal CustomUserDetails currentUser,
                            Model model) {
        Job job = jobService.getJobAndIncrementViews(id);
        model.addAttribute("job", job);

        boolean hasApplied = false;
        boolean isSaved = false;
        if (currentUser != null && currentUser.getRole() == Role.JOB_SEEKER) {
            hasApplied = applicationService.hasApplied(currentUser.getId(), id);
            isSaved = savedJobService.isJobSaved(currentUser.getId(), id);
        }
        model.addAttribute("hasApplied", hasApplied);
        model.addAttribute("isSaved", isSaved);
        return "jobs/detail";
    }

    @GetMapping("/companies/{id}")
    public String companyDetail(@PathVariable Long id,
                                @RequestParam(defaultValue = "0") int page,
                                Model model) {
        EmployerProfile company = employerProfileService.getById(id);
        Page<Job> companyJobs = jobService.getEmployerJobs(id, PageRequest.of(page, 6));
        model.addAttribute("company", company);
        model.addAttribute("companyJobs", companyJobs);
        return "jobs/company";
    }
}
