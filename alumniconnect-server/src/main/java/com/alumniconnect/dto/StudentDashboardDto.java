package com.alumniconnect.dto;

import java.util.List;

public class StudentDashboardDto {
    private String fullName;
    private int profileCompletionPercentage;
    private long connectionCount;
    private long unreadMessagesCount;
    private long unreadNotificationsCount;
    private List<UserSummaryDto> suggestedAlumni;
    private List<JobPostingDto> latestJobs;
    private List<JobPostingDto> upcomingOpportunities;
    private List<PostDto> recentUpdates;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getProfileCompletionPercentage() {
        return profileCompletionPercentage;
    }

    public void setProfileCompletionPercentage(int profileCompletionPercentage) {
        this.profileCompletionPercentage = profileCompletionPercentage;
    }

    public long getConnectionCount() {
        return connectionCount;
    }

    public void setConnectionCount(long connectionCount) {
        this.connectionCount = connectionCount;
    }

    public long getUnreadMessagesCount() {
        return unreadMessagesCount;
    }

    public void setUnreadMessagesCount(long unreadMessagesCount) {
        this.unreadMessagesCount = unreadMessagesCount;
    }

    public long getUnreadNotificationsCount() {
        return unreadNotificationsCount;
    }

    public void setUnreadNotificationsCount(long unreadNotificationsCount) {
        this.unreadNotificationsCount = unreadNotificationsCount;
    }

    public List<UserSummaryDto> getSuggestedAlumni() {
        return suggestedAlumni;
    }

    public void setSuggestedAlumni(List<UserSummaryDto> suggestedAlumni) {
        this.suggestedAlumni = suggestedAlumni;
    }

    public List<JobPostingDto> getLatestJobs() {
        return latestJobs;
    }

    public void setLatestJobs(List<JobPostingDto> latestJobs) {
        this.latestJobs = latestJobs;
    }

    public List<JobPostingDto> getUpcomingOpportunities() {
        return upcomingOpportunities;
    }

    public void setUpcomingOpportunities(List<JobPostingDto> upcomingOpportunities) {
        this.upcomingOpportunities = upcomingOpportunities;
    }

    public List<PostDto> getRecentUpdates() {
        return recentUpdates;
    }

    public void setRecentUpdates(List<PostDto> recentUpdates) {
        this.recentUpdates = recentUpdates;
    }
}
