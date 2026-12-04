package com.alumniconnect.dto;

import jakarta.validation.constraints.Size;

public class ResolveReportRequest {
    private boolean approveRemoval;

    @Size(max = 500)
    private String resolutionNote;

    public boolean isApproveRemoval() {
        return approveRemoval;
    }

    public void setApproveRemoval(boolean approveRemoval) {
        this.approveRemoval = approveRemoval;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote;
    }
}
