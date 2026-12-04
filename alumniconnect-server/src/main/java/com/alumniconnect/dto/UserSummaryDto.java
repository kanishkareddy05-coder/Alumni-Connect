package com.alumniconnect.dto;

import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.AlumniVerificationStatus;
import com.alumniconnect.entity.Role;

public class UserSummaryDto {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private String department;
    private Integer graduationYear;
    private AccountStatus accountStatus;
    private AlumniVerificationStatus alumniVerificationStatus;
    private String profilePictureUrl;
    private String headline;
    private String company;
    private String industry;
    private String skills;
    private String location;
    private boolean availableForMentorship;
    private boolean connected;
    private String connectionStatus; // NONE, CONNECTED, SENT_PENDING, RECEIVED_PENDING

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public AlumniVerificationStatus getAlumniVerificationStatus() {
        return alumniVerificationStatus;
    }

    public void setAlumniVerificationStatus(AlumniVerificationStatus alumniVerificationStatus) {
        this.alumniVerificationStatus = alumniVerificationStatus;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isAvailableForMentorship() {
        return availableForMentorship;
    }

    public void setAvailableForMentorship(boolean availableForMentorship) {
        this.availableForMentorship = availableForMentorship;
    }

    public boolean isConnected() {
        return connected;
    }

    public void setConnected(boolean connected) {
        this.connected = connected;
    }

    public String getConnectionStatus() {
        return connectionStatus;
    }

    public void setConnectionStatus(String connectionStatus) {
        this.connectionStatus = connectionStatus;
    }
}
