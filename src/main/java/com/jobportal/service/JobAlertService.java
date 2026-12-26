package com.jobportal.service;

import com.jobportal.dto.JobAlertDto;
import com.jobportal.entity.AlertFrequency;
import com.jobportal.entity.JobAlert;

import java.util.List;

public interface JobAlertService {

    List<JobAlert> getUserAlerts(Long userId);

    JobAlert createAlert(Long userId, JobAlertDto dto);

    void toggleAlert(Long userId, Long alertId);

    void deleteAlert(Long userId, Long alertId);

    int processAlertsForFrequency(AlertFrequency frequency);
}
