package com.jobportal.dto;

import com.jobportal.entity.AlertFrequency;
import com.jobportal.entity.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO for creating or updating a Job Alert.
 */
public class JobAlertDto {

    @NotBlank(message = "Keywords are required")
    @Size(max = 500)
    private String keywords;

    @Size(max = 255)
    private String location;

    private JobType jobType;

    @NotNull(message = "Alert frequency is required")
    private AlertFrequency frequency = AlertFrequency.DAILY;

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public JobType getJobType() {
        return jobType;
    }

    public void setJobType(JobType jobType) {
        this.jobType = jobType;
    }

    public AlertFrequency getFrequency() {
        return frequency;
    }

    public void setFrequency(AlertFrequency frequency) {
        this.frequency = frequency;
    }
}
