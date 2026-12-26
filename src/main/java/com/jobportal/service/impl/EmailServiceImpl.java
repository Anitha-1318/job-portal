package com.jobportal.service.impl;

import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobAlert;
import com.jobportal.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Email notification service with safe fallback logging when SMTP credentials are not set.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendApplicationSubmittedEmail(Application application) {
        String to = application.getUser().getEmail();
        String subject = "Application Submitted: " + application.getJob().getTitle();
        String body = "Hello " + application.getUser().getFullName() + ",\n\n"
                + "Your application for \"" + application.getJob().getTitle() + "\" at "
                + application.getJob().getEmployer().getCompanyName() + " has been received.\n"
                + "Current Status: " + application.getStatus().getDisplayName() + "\n\n"
                + "Best regards,\nJob Portal & Recruitment Platform";
        sendEmailAsync(to, subject, body);
    }

    @Override
    public void sendNewApplicantNotificationToEmployer(Application application) {
        String to = application.getJob().getEmployer().getUser().getEmail();
        String subject = "New Applicant for " + application.getJob().getTitle();
        String body = "Hello " + application.getJob().getEmployer().getCompanyName() + " Team,\n\n"
                + application.getUser().getFullName() + " has applied for \"" + application.getJob().getTitle() + "\".\n"
                + "Log in to your Employer Dashboard to review the candidate profile and resume.\n\n"
                + "Best regards,\nJob Portal & Recruitment Platform";
        sendEmailAsync(to, subject, body);
    }

    @Override
    public void sendApplicationStatusChangedEmail(Application application) {
        String to = application.getUser().getEmail();
        String subject = "Application Update: " + application.getJob().getTitle();
        String body = "Hello " + application.getUser().getFullName() + ",\n\n"
                + "The status of your application for \"" + application.getJob().getTitle() + "\" at "
                + application.getJob().getEmployer().getCompanyName() + " has been updated to: "
                + application.getStatus().getDisplayName() + ".\n\n"
                + "Log in to your Job Seeker Dashboard for details.\n\n"
                + "Best regards,\nJob Portal & Recruitment Platform";
        sendEmailAsync(to, subject, body);
    }

    @Override
    public void sendJobAlertDigestEmail(JobAlert alert, List<Job> matchingJobs) {
        String to = alert.getUser().getEmail();
        String subject = "Job Alert: " + matchingJobs.size() + " matching job(s) for \"" + alert.getKeywords() + "\"";
        StringBuilder body = new StringBuilder();
        body.append("Hello ").append(alert.getUser().getFullName()).append(",\n\n")
                .append("Here are recent jobs matching your alert (").append(alert.getKeywords()).append("):\n\n");
        for (Job job : matchingJobs) {
            body.append("- ").append(job.getTitle())
                    .append(" at ").append(job.getEmployer().getCompanyName())
                    .append(" (").append(job.getLocation()).append(")\n");
        }
        body.append("\nLog in to view full details and apply.\n\nBest regards,\nJob Portal & Recruitment Platform");
        sendEmailAsync(to, subject, body.toString());
    }

    private void sendEmailAsync(String to, String subject, String body) {
        CompletableFuture.runAsync(() -> sendEmailSafely(to, subject, body));
    }

    private void sendEmailSafely(String to, String subject, String body) {
        if (mailUsername == null || mailUsername.isBlank()) {
            log.info("[MAIL-SIMULATED] To: {} | Subject: {}", to, subject);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
        }
    }
}
