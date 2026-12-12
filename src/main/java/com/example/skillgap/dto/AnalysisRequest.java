package com.example.skillgap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnalysisRequest {

    @NotBlank(message = "Resume text is required")
    @Size(max = 50000, message = "Resume text must be 50,000 characters or fewer")
    private String resumeText;

    @NotBlank(message = "Job description is required")
    @Size(max = 50000, message = "Job description must be 50,000 characters or fewer")
    private String jobDescription;

    public AnalysisRequest() {
    }

    public AnalysisRequest(String resumeText, String jobDescription) {
        this.resumeText = resumeText;
        this.jobDescription = jobDescription;
    }

    public String getResumeText() {
        return resumeText;
    }

    public void setResumeText(String resumeText) {
        this.resumeText = resumeText;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }
}
