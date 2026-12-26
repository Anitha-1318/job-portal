package com.jobportal.controller;

import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.Role;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.UnauthorizedActionException;
import com.jobportal.security.CustomUserDetails;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeAndAuthController {

    private final JobService jobService;
    private final UserService userService;

    public HomeAndAuthController(JobService jobService, UserService userService) {
        this.jobService = jobService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featuredJobs", jobService.getFeaturedActiveJobs());
        return "index";
    }

    @GetMapping("/login")
    public String loginPage(@AuthenticationPrincipal CustomUserDetails currentUser) {
        if (currentUser != null) {
            return redirectByRole(currentUser.getRole());
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        if (currentUser != null) {
            return redirectByRole(currentUser.getRole());
        }
        model.addAttribute("registerRequest", new RegisterRequest());
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegistration(@Valid @ModelAttribute("registerRequest") RegisterRequest request,
                                     BindingResult bindingResult,
                                     Model model,
                                     RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        if (request.getRole() == Role.ADMIN) {
            model.addAttribute("errorMessage", "Admin accounts cannot be publicly registered.");
            return "auth/register";
        }
        try {
            userService.registerUser(request);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Account created successfully! Please sign in with your credentials.");
            return "redirect:/login";
        } catch (DuplicateResourceException | IllegalArgumentException | UnauthorizedActionException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("status", 403);
        model.addAttribute("error", "Access Denied");
        model.addAttribute("message", "You do not have permission to access this page.");
        return "error/error";
    }

    private String redirectByRole(Role role) {
        if (role == Role.ADMIN) {
            return "redirect:/admin/dashboard";
        }
        if (role == Role.EMPLOYER) {
            return "redirect:/employer/dashboard";
        }
        return "redirect:/seeker/dashboard";
    }
}
