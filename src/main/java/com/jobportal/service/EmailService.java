package com.jobportal.service;

import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobAlert;

import java.util.List;

public interface EmailService {

    void sendApplicationSubmittedEmail(Application application);

    void sendNewApplicantNotificationToEmployer(Application application);

    void sendApplicationStatusChangedEmail(Application application);

    void sendJobAlertDigestEmail(JobAlert alert, List<Job> matchingJobs);
}
