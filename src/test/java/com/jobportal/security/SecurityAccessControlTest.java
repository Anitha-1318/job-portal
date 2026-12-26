package com.jobportal.security;

import com.jobportal.config.SecurityConfig;
import com.jobportal.controller.HomeAndAuthController;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = HomeAndAuthController.class)
@Import({SecurityConfig.class, RoleBasedAuthenticationSuccessHandler.class})
class SecurityAccessControlTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobService jobService;

    @MockitoBean
    private UserService userService;

    @Test
    void homePage_isPubliclyAccessible() throws Exception {
        when(jobService.getFeaturedActiveJobs()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    void protectedRoutes_redirectAnonymousUsersToLogin() throws Exception {
        mockMvc.perform(get("/seeker/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/employer/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "JOB_SEEKER")
    void jobSeeker_cannotAccessEmployerOrAdminRoutes() throws Exception {
        mockMvc.perform(get("/employer/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYER")
    void employer_cannotAccessSeekerOrAdminRoutes() throws Exception {
        mockMvc.perform(get("/seeker/dashboard"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden());
    }
}
