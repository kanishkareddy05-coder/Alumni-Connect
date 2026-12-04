package com.alumniconnect.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionDto {
    private Long connectionId;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String department;
    private Integer graduationYear;
    private String alumniVerificationStatus;
    private String headline;
    private String company;
    private String location;
    private String profilePictureUrl;
    private LocalDateTime connectedSince;

    public Long getConnectionId() { return connectionId; }
    public void setConnectionId(Long connectionId) { this.connectionId = connectionId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public Integer getGraduationYear() { return graduationYear; }
    public void setGraduationYear(Integer graduationYear) { this.graduationYear = graduationYear; }
    public String getAlumniVerificationStatus() { return alumniVerificationStatus; }
    public void setAlumniVerificationStatus(String alumniVerificationStatus) { this.alumniVerificationStatus = alumniVerificationStatus; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getProfilePictureUrl() { return profilePictureUrl; }
    public void setProfilePictureUrl(String profilePictureUrl) { this.profilePictureUrl = profilePictureUrl; }
    public LocalDateTime getConnectedSince() { return connectedSince; }
    public void setConnectedSince(LocalDateTime connectedSince) { this.connectedSince = connectedSince; }
}
