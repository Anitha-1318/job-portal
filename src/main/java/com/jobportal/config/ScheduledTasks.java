package com.jobportal.config;

import com.jobportal.entity.AlertFrequency;
import com.jobportal.service.JobAlertService;
import com.jobportal.service.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled tasks for job expiration and job alert digests.
 */
@Component
public class ScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);

    private final JobService jobService;
    private final JobAlertService jobAlertService;

    public ScheduledTasks(JobService jobService, JobAlertService jobAlertService) {
        this.jobService = jobService;
        this.jobAlertService = jobAlertService;
    }

    @Scheduled(cron = "0 0 * * * *")
    public void closeExpiredJobs() {
        int closed = jobService.expireOldJobs();
        if (closed > 0) {
            log.info("Closed {} expired job posting(s).", closed);
        }
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void sendDailyJobAlerts() {
        int sent = jobAlertService.processAlertsForFrequency(AlertFrequency.DAILY);
        if (sent > 0) {
            log.info("Processed {} daily job alert(s).", sent);
        }
    }

    @Scheduled(cron = "0 0 8 * * MON")
    public void sendWeeklyJobAlerts() {
        int sent = jobAlertService.processAlertsForFrequency(AlertFrequency.WEEKLY);
        if (sent > 0) {
            log.info("Processed {} weekly job alert(s).", sent);
        }
    }
}
