package com.alumniconnect.controller;

import com.alumniconnect.dto.JobApplicationDto;
import com.alumniconnect.dto.JobApplicationRequest;
import com.alumniconnect.dto.JobPostingDto;
import com.alumniconnect.dto.JobPostingRequest;
import com.alumniconnect.entity.JobStatus;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<JobPostingDto>> searchJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) JobStatus status) {
        return ResponseEntity.ok(jobService.searchJobs(
                SecurityUtils.getCurrentUserId(), title, company, location, status));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<List<JobPostingDto>> myJobs() {
        return ResponseEntity.ok(jobService.getMyJobs(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<JobPostingDto> createJob(@Valid @RequestBody JobPostingRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.createJob(SecurityUtils.getCurrentUserId(), req));
    }

    @PutMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<JobPostingDto> updateJob(@PathVariable Long jobId,
                                                   @Valid @RequestBody JobPostingRequest req) {
        return ResponseEntity.ok(jobService.updateJob(SecurityUtils.getCurrentUserId(), jobId, req));
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<Map<String, String>> deleteJob(@PathVariable Long jobId) {
        jobService.deleteJob(SecurityUtils.getCurrentUserId(), jobId);
        return ResponseEntity.ok(Map.of("message", "Job posting deleted"));
    }

    @PostMapping("/{jobId}/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<JobApplicationDto> applyToJob(@PathVariable Long jobId,
                                                        @RequestBody(required = false) JobApplicationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.applyToJob(SecurityUtils.getCurrentUserId(), jobId, req));
    }

    @GetMapping("/{jobId}/applications")
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<List<JobApplicationDto>> getApplicationsForJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getApplicationsForJob(SecurityUtils.getCurrentUserId(), jobId));
    }

    @GetMapping("/applications/mine")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<JobApplicationDto>> getMyApplications() {
        return ResponseEntity.ok(jobService.getMyApplications(SecurityUtils.getCurrentUserId()));
    }
}
