package com.alumniconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "job_applications",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_job_applicant", columnNames = {"job_id", "applicant_id"})
        },
        indexes = {
                @Index(name = "idx_job_app_applicant", columnList = "applicant_id")
        })
public class JobApplication extends BaseTimestampEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private JobPosting job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @Column(name = "cover_note", columnDefinition = "TEXT")
    private String coverNote;

    @Column(name = "resume_or_portfolio_url", length = 300)
    private String resumeOrPortfolioUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.SUBMITTED;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public JobPosting getJob() {
        return job;
    }

    public void setJob(JobPosting job) {
        this.job = job;
    }

    public User getApplicant() {
        return applicant;
    }

    public void setApplicant(User applicant) {
        this.applicant = applicant;
    }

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

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}
