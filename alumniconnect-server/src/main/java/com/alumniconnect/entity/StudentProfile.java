package com.alumniconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_profiles",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_profiles_user", columnNames = "user_id")
        },
        indexes = {
                @Index(name = "idx_student_location", columnList = "location")
        })
public class StudentProfile extends BaseTimestampEntity {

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

    @Column(name = "current_academic_year", length = 50)
    private String currentAcademicYear;

    @Column(name = "course", length = 150)
    private String course;

    @Column(name = "technical_interests", columnDefinition = "TEXT")
    private String technicalInterests;

    @Column(name = "career_interests", columnDefinition = "TEXT")
    private String careerInterests;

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
}
