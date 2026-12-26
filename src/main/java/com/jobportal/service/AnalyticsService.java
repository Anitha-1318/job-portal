package com.jobportal.service;

import java.util.Map;

public interface AnalyticsService {

    Map<String, Object> getJobSeekerStats(Long userId);

    Map<String, Object> getEmployerStats(Long employerId);

    Map<String, Object> getPlatformStats();
}
