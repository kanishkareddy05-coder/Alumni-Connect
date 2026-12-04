package com.alumniconnect.service;

import com.alumniconnect.dto.JobApplicationDto;
import com.alumniconnect.dto.JobApplicationRequest;
import com.alumniconnect.dto.JobPostingDto;
import com.alumniconnect.dto.JobPostingRequest;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.BadRequestException;
import com.alumniconnect.exception.DuplicateResourceException;
import com.alumniconnect.exception.ForbiddenException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.JobApplicationRepository;
import com.alumniconnect.repository.JobPostingRepository;
import com.alumniconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobService {

    private final JobPostingRepository jobPostingRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public JobService(JobPostingRepository jobPostingRepository,
                      JobApplicationRepository jobApplicationRepository,
                      UserRepository userRepository,
                      NotificationService notificationService) {
        this.jobPostingRepository = jobPostingRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public JobPostingDto createJob(Long userId, JobPostingRequest req) {
        User poster = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (poster.getRole() != Role.ALUMNI && poster.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only Alumni or Administrators can publish job opportunities");
        }

        JobPosting job = new JobPosting();
        job.setPostedBy(poster);
        applyRequestFields(job, req);
        job.setStatus(req.getStatus() != null ? req.getStatus() : JobStatus.ACTIVE);
        JobPosting saved = jobPostingRepository.save(job);
        return toDto(saved, userId);
    }

    @Transactional
    public JobPostingDto updateJob(Long userId, Long jobId, JobPostingRequest req) {
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!job.getPostedBy().getId().equals(userId) && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You can only edit your own job postings");
        }

        applyRequestFields(job, req);
        if (req.getStatus() != null) {
            job.setStatus(req.getStatus());
        }
        return toDto(jobPostingRepository.save(job), userId);
    }

    @Transactional
    public void deleteJob(Long userId, Long jobId) {
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!job.getPostedBy().getId().equals(userId) && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You can only delete your own job postings");
        }
        jobApplicationRepository.deleteByJobId(jobId);
        jobPostingRepository.delete(job);
    }

    @Transactional(readOnly = true)
    public List<JobPostingDto> searchJobs(Long currentUserId, String title, String company, String location, JobStatus status) {
        JobStatus dbStatusFilter = (status == JobStatus.CLOSED) ? JobStatus.CLOSED : null;
        return jobPostingRepository.searchJobs(blankToNull(title), blankToNull(company), blankToNull(location), dbStatusFilter)
                .stream()
                .map(j -> toDto(j, currentUserId))
                .filter(dto -> status == null || dto.getStatus() == status)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobPostingDto> getMyJobs(Long userId) {
        return jobPostingRepository.findByPostedByIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(j -> toDto(j, userId))
                .toList();
    }

    @Transactional
    public JobApplicationDto applyToJob(Long studentId, Long jobId, JobApplicationRequest req) {
        User applicant = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (applicant.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can express interest or apply for job opportunities");
        }

        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
        if (effectiveStatus(job) != JobStatus.ACTIVE) {
            throw new BadRequestException("This job opportunity is no longer accepting applications");
        }
        if (jobApplicationRepository.existsByJobIdAndApplicantId(jobId, studentId)) {
            throw new DuplicateResourceException("You have already expressed interest in this job posting");
        }

        JobApplication app = new JobApplication();
        app.setJob(job);
        app.setApplicant(applicant);
        app.setCoverNote(req != null ? trimOrNull(req.getCoverNote()) : null);
        app.setResumeOrPortfolioUrl(req != null ? trimOrNull(req.getResumeOrPortfolioUrl()) : null);
        app.setStatus(ApplicationStatus.SUBMITTED);
        JobApplication saved = jobApplicationRepository.save(app);

        notificationService.createNotification(
                job.getPostedBy(),
                NotificationType.JOB_APPLICATION,
                "New Job Interest",
                applicant.getFullName() + " expressed interest in '" + job.getJobTitle() + "' at " + job.getCompanyName() + ".",
                job.getId()
        );

        return toApplicationDto(saved);
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDto> getApplicationsForJob(Long requesterId, Long jobId) {
        JobPosting job = jobPostingRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found"));
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!job.getPostedBy().getId().equals(requesterId) && requester.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only the job poster or an administrator can view applications");
        }
        return jobApplicationRepository.findByJobIdOrderByCreatedAtDesc(jobId)
                .stream()
                .map(this::toApplicationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<JobApplicationDto> getMyApplications(Long studentId) {
        return jobApplicationRepository.findByApplicantIdOrderByCreatedAtDesc(studentId)
                .stream()
                .map(this::toApplicationDto)
                .toList();
    }

    private void applyRequestFields(JobPosting job, JobPostingRequest req) {
        job.setJobTitle(req.getJobTitle().trim());
        job.setCompanyName(req.getCompanyName().trim());
        job.setJobDescription(req.getJobDescription().trim());
        job.setLocation(req.getLocation().trim());
        job.setEmploymentType(req.getEmploymentType());
        job.setRequiredSkills(trimOrNull(req.getRequiredSkills()));
        job.setApplicationDeadline(req.getApplicationDeadline());
        job.setContactInfo(trimOrNull(req.getContactInfo()));
    }

    private JobStatus effectiveStatus(JobPosting job) {
        if (job.getStatus() == JobStatus.ACTIVE
                && job.getApplicationDeadline() != null
                && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            return JobStatus.EXPIRED;
        }
        return job.getStatus();
    }

    public JobPostingDto toDto(JobPosting j, Long currentUserId) {
        JobPostingDto dto = new JobPostingDto();
        dto.setId(j.getId());
        dto.setPostedById(j.getPostedBy().getId());
        dto.setPostedByName(j.getPostedBy().getFullName());
        dto.setJobTitle(j.getJobTitle());
        dto.setCompanyName(j.getCompanyName());
        dto.setJobDescription(j.getJobDescription());
        dto.setLocation(j.getLocation());
        dto.setEmploymentType(j.getEmploymentType());
        dto.setRequiredSkills(j.getRequiredSkills());
        dto.setApplicationDeadline(j.getApplicationDeadline());
        dto.setContactInfo(j.getContactInfo());
        dto.setStatus(effectiveStatus(j));
        dto.setApplicationCount(jobApplicationRepository.countByJobId(j.getId()));
        dto.setAlreadyApplied(currentUserId != null && jobApplicationRepository.existsByJobIdAndApplicantId(j.getId(), currentUserId));
        dto.setCreatedAt(j.getCreatedAt());
        dto.setUpdatedAt(j.getUpdatedAt());
        return dto;
    }

    private JobApplicationDto toApplicationDto(JobApplication a) {
        JobApplicationDto dto = new JobApplicationDto();
        dto.setId(a.getId());
        dto.setJobId(a.getJob().getId());
        dto.setJobTitle(a.getJob().getJobTitle());
        dto.setCompanyName(a.getJob().getCompanyName());
        dto.setApplicantId(a.getApplicant().getId());
        dto.setApplicantName(a.getApplicant().getFullName());
        dto.setApplicantEmail(a.getApplicant().getEmail());
        dto.setApplicantDepartment(a.getApplicant().getDepartment());
        dto.setApplicantGraduationYear(a.getApplicant().getGraduationYear());
        dto.setCoverNote(a.getCoverNote());
        dto.setResumeOrPortfolioUrl(a.getResumeOrPortfolioUrl());
        dto.setStatus(a.getStatus());
        dto.setCreatedAt(a.getCreatedAt());
        return dto;
    }

    private static String trimOrNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
