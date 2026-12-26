package com.jobportal.security;

import com.jobportal.entity.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Redirects authenticated users to their role-specific dashboard.
 */
@Component
public class RoleBasedAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String targetUrl = "/";
        if (authentication.getPrincipal() instanceof CustomUserDetails details) {
            Role role = details.getRole();
            if (role == Role.ADMIN) {
                targetUrl = "/admin/dashboard";
            } else if (role == Role.EMPLOYER) {
                targetUrl = "/employer/dashboard";
            } else if (role == Role.JOB_SEEKER) {
                targetUrl = "/seeker/dashboard";
            }
        }
        response.sendRedirect(request.getContextPath() + targetUrl);
    }
}
