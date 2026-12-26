package com.jobportal.dto;

import jakarta.validation.constraints.Size;

/**
 * DTO for submitting a job application.
 */
public class ApplicationSubmitDto {

    @Size(max = 5000, message = "Cover letter cannot exceed 5000 characters")
    private String coverLetter;

    public String getCoverLetter() {
        return coverLetter;
    }

    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
}
