package com.alumniconnect.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AdminDashboardDto {
    private long totalUsers;
    private long totalStudents;
    private long totalAlumni;
    private long pendingAlumniVerifications;
    private long activeJobPostings;
    private long totalDiscussionPosts;
    private long pendingReportsCount;
    private List<UserSummaryDto> pendingVerifications = new ArrayList<>();
    private List<ReportDto> pendingReports = new ArrayList<>();

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getTotalAlumni() { return totalAlumni; }
    public void setTotalAlumni(long totalAlumni) { this.totalAlumni = totalAlumni; }
    public long getPendingAlumniVerifications() { return pendingAlumniVerifications; }
    public void setPendingAlumniVerifications(long pendingAlumniVerifications) { this.pendingAlumniVerifications = pendingAlumniVerifications; }
    public long getActiveJobPostings() { return activeJobPostings; }
    public void setActiveJobPostings(long activeJobPostings) { this.activeJobPostings = activeJobPostings; }
    public long getTotalDiscussionPosts() { return totalDiscussionPosts; }
    public void setTotalDiscussionPosts(long totalDiscussionPosts) { this.totalDiscussionPosts = totalDiscussionPosts; }
    public long getPendingReportsCount() { return pendingReportsCount; }
    public void setPendingReportsCount(long pendingReportsCount) { this.pendingReportsCount = pendingReportsCount; }
    public List<UserSummaryDto> getPendingVerifications() { return pendingVerifications; }
    public void setPendingVerifications(List<UserSummaryDto> pendingVerifications) { this.pendingVerifications = pendingVerifications; }
    public List<ReportDto> getPendingReports() { return pendingReports; }
    public void setPendingReports(List<ReportDto> pendingReports) { this.pendingReports = pendingReports; }
}
