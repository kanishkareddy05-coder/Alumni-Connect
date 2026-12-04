package com.alumniconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "alumni_profiles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_alumni_profiles_user", columnNames = "user_id")
        },
        indexes = {
                @Index(name = "idx_alumni_company", columnList = "current_company"),
                @Index(name = "idx_alumni_industry", columnList = "industry"),
                @Index(name = "idx_alumni_location", columnList = "location")
        })
public class AlumniProfile extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "profile_picture_url", length = 500)
    private String profilePictureUrl;

    @Column(name = "institution", length = 200)
    private String institution;

    @Column(name = "skills", columnDefinition = "TEXT")
    private String skills;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "location", length = 150)
    private String location;

    @Column(name = "current_company", length = 150)
    private String currentCompany;

    @Column(name = "current_designation", length = 150)
    private String currentDesignation;

    @Column(name = "industry", length = 120)
    private String industry;

    @Column(name = "previous_employment", columnDefinition = "TEXT")
    private String previousEmployment;

    @Column(name = "professional_experience", columnDefinition = "TEXT")
    private String professionalExperience;

    @Column(name = "linkedin_url", length = 300)
    private String linkedinUrl;

    @Column(name = "available_for_mentorship", nullable = false)
    private boolean availableForMentorship = false;

    @Column(name = "mentorship_topics", columnDefinition = "TEXT")
    private String mentorshipTopics;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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
