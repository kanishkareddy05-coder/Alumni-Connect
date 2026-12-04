package com.alumniconnect.dto;

import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.AlumniVerificationStatus;
import com.alumniconnect.entity.Role;

public class ProfileDto {
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private String department;
    private Integer graduationYear;
    private AccountStatus accountStatus;
    private AlumniVerificationStatus alumniVerificationStatus;

    private String profilePictureUrl;
    private String institution;
    private String skills;
    private String bio;
    private String location;
    private int completionPercentage;

    // Student fields
    private String currentAcademicYear;
    private String course;
    private String technicalInterests;
    private String careerInterests;

    // Alumni fields
    private String currentCompany;
    private String currentDesignation;
    private String industry;
    private String previousEmployment;
    private String professionalExperience;
    private String linkedinUrl;
    private boolean availableForMentorship;
    private String mentorshipTopics;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public String getInstitution() {
        return institution;
    }

    public void setInstitution(String institution) {
        this.institution = institution;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCompletionPercentage() {
        return completionPercentage;
    }

    public void setCompletionPercentage(int completionPercentage) {
        this.completionPercentage = completionPercentage;
    }

    public String getCurrentAcademicYear() {
        return currentAcademicYear;
    }

    public void setCurrentAcademicYear(String currentAcademicYear) {
        this.currentAcademicYear = currentAcademicYear;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getTechnicalInterests() {
        return technicalInterests;
    }

    public void setTechnicalInterests(String technicalInterests) {
        this.technicalInterests = technicalInterests;
    }

    public String getCareerInterests() {
        return careerInterests;
    }

    public void setCareerInterests(String careerInterests) {
        this.careerInterests = careerInterests;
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

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getPreviousEmployment() {
        return previousEmployment;
    }

    public void setPreviousEmployment(String previousEmployment) {
        this.previousEmployment = previousEmployment;
    }

    public String getProfessionalExperience() {
        return professionalExperience;
    }

    public void setProfessionalExperience(String professionalExperience) {
        this.professionalExperience = professionalExperience;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public boolean isAvailableForMentorship() {
        return availableForMentorship;
    }

    public void setAvailableForMentorship(boolean availableForMentorship) {
        this.availableForMentorship = availableForMentorship;
    }

    public String getMentorshipTopics() {
        return mentorshipTopics;
    }

    public void setMentorshipTopics(String mentorshipTopics) {
        this.mentorshipTopics = mentorshipTopics;
    }
}
