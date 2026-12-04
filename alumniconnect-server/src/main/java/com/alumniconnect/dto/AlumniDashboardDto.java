package com.alumniconnect.dto;

import com.alumniconnect.entity.AlumniVerificationStatus;
import java.util.List;

public class AlumniDashboardDto {
    private String fullName;
    private AlumniVerificationStatus verificationStatus;
    private int profileCompletionPercentage;
    private String currentCompany;
    private String currentDesignation;
    private long pendingConnectionRequestsCount;
    private long connectionCount;
    private long postedJobsCount;
    private long unreadMessagesCount;
    private long studentNetworkingActivityCount;
    private List<ConnectionRequestDto> pendingRequests;
    private List<JobPostingDto> myJobPostings;
    private List<PostDto> recentUpdates;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public AlumniVerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(AlumniVerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public int getProfileCompletionPercentage() {
        return profileCompletionPercentage;
    }

    public void setProfileCompletionPercentage(int profileCompletionPercentage) {
        this.profileCompletionPercentage = profileCompletionPercentage;
    }

    public String getCurrentCompany() {
        return currentCompany;
    }

    public void setCurrentCompany(String currentCompany) {
        this.currentCompany = currentCompany;
    }

    public String getCurrentDesignation() {
        return currentDesignation;
    }

    public void setCurrentDesignation(String currentDesignation) {
        this.currentDesignation = currentDesignation;
    }

    public long getPendingConnectionRequestsCount() {
        return pendingConnectionRequestsCount;
    }

    public void setPendingConnectionRequestsCount(long pendingConnectionRequestsCount) {
        this.pendingConnectionRequestsCount = pendingConnectionRequestsCount;
    }

    public long getConnectionCount() {
        return connectionCount;
    }

    public void setConnectionCount(long connectionCount) {
        this.connectionCount = connectionCount;
    }

    public long getPostedJobsCount() {
        return postedJobsCount;
    }

    public void setPostedJobsCount(long postedJobsCount) {
        this.postedJobsCount = postedJobsCount;
    }

    public long getUnreadMessagesCount() {
        return unreadMessagesCount;
    }

    public void setUnreadMessagesCount(long unreadMessagesCount) {
        this.unreadMessagesCount = unreadMessagesCount;
    }

    public long getStudentNetworkingActivityCount() {
        return studentNetworkingActivityCount;
    }

    public void setStudentNetworkingActivityCount(long studentNetworkingActivityCount) {
        this.studentNetworkingActivityCount = studentNetworkingActivityCount;
    }

    public List<ConnectionRequestDto> getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(List<ConnectionRequestDto> pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public List<JobPostingDto> getMyJobPostings() {
        return myJobPostings;
    }

    public void setMyJobPostings(List<JobPostingDto> myJobPostings) {
        this.myJobPostings = myJobPostings;
    }

    public List<PostDto> getRecentUpdates() {
        return recentUpdates;
    }

    public void setRecentUpdates(List<PostDto> recentUpdates) {
        this.recentUpdates = recentUpdates;
    }
}
