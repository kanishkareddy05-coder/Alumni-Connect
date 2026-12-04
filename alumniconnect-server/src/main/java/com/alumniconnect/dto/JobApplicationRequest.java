package com.alumniconnect.dto;

import jakarta.validation.constraints.Size;

public class JobApplicationRequest {

    @Size(max = 2000)
    private String coverNote;

    @Size(max = 300)
    private String resumeOrPortfolioUrl;

    public String getCoverNote() {
        return coverNote;
    }

    public void setCoverNote(String coverNote) {
        this.coverNote = coverNote;
    }

    public String getResumeOrPortfolioUrl() {
        return resumeOrPortfolioUrl;
    }

    public void setResumeOrPortfolioUrl(String resumeOrPortfolioUrl) {
        this.resumeOrPortfolioUrl = resumeOrPortfolioUrl;
    }
}
