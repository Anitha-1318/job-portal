package com.jobportal.dto;

import com.jobportal.entity.ExperienceLevel;
import com.jobportal.entity.JobType;

import java.math.BigDecimal;

/**
 * Filter criteria for searching active jobs.
 */
public class JobSearchFilterDto {

    private String keyword;
    private String location;
    private JobType jobType;
    private ExperienceLevel experienceLevel;
    private BigDecimal minSalary;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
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

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(ExperienceLevel experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public BigDecimal getMinSalary() {
        return minSalary;
    }

    public void setMinSalary(BigDecimal minSalary) {
        this.minSalary = minSalary;
    }
}
