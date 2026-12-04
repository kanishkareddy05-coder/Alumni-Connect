package com.alumniconnect.controller;

import com.alumniconnect.dto.AdminDashboardDto;
import com.alumniconnect.dto.ReportDto;
import com.alumniconnect.dto.ResolveReportRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.AlumniVerificationStatus;
import com.alumniconnect.entity.ReportStatus;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.AdminService;
import com.alumniconnect.service.DiscussionService;
import com.alumniconnect.service.JobService;
import com.alumniconnect.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final JobService jobService;
    private final PostService postService;
    private final DiscussionService discussionService;

    public AdminController(AdminService adminService,
                           JobService jobService,
                           PostService postService,
                           DiscussionService discussionService) {
        this.adminService = adminService;
        this.jobService = jobService;
        this.postService = postService;
        this.discussionService = discussionService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDto> getDashboard() {
        return ResponseEntity.ok(adminService.getAdminDashboard(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryDto>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/users/{userId}/verify")
    public ResponseEntity<UserSummaryDto> verifyAlumni(@PathVariable Long userId,
                                                       @RequestParam AlumniVerificationStatus status) {
        return ResponseEntity.ok(adminService.verifyAlumni(SecurityUtils.getCurrentUserId(), userId, status));
    }

    @PostMapping("/users/{userId}/status")
    public ResponseEntity<UserSummaryDto> updateAccountStatus(@PathVariable Long userId,
                                                              @RequestParam AccountStatus status) {
        return ResponseEntity.ok(adminService.updateAccountStatus(SecurityUtils.getCurrentUserId(), userId, status));
    }

    @GetMapping("/reports")
    public ResponseEntity<List<ReportDto>> getReports(@RequestParam(required = false) ReportStatus status) {
        return ResponseEntity.ok(adminService.getAllReports(status));
    }

    @PostMapping("/reports/{reportId}/resolve")
    public ResponseEntity<ReportDto> resolveReport(@PathVariable Long reportId,
                                                   @Valid @RequestBody ResolveReportRequest req) {
        return ResponseEntity.ok(adminService.resolveReport(SecurityUtils.getCurrentUserId(), reportId, req));
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<Map<String, String>> removeJob(@PathVariable Long jobId) {
        jobService.deleteJob(SecurityUtils.getCurrentUserId(), jobId);
        return ResponseEntity.ok(Map.of("message", "Job posting removed by administrator"));
    }

    @DeleteMapping("/posts/{postId}")
    public ResponseEntity<Map<String, String>> removePost(@PathVariable Long postId) {
        postService.deletePost(SecurityUtils.getCurrentUserId(), postId);
        return ResponseEntity.ok(Map.of("message", "Post removed by administrator"));
    }

    @DeleteMapping("/discussions/{discussionId}")
    public ResponseEntity<Map<String, String>> removeDiscussion(@PathVariable Long discussionId) {
        discussionService.deleteDiscussion(SecurityUtils.getCurrentUserId(), discussionId);
        return ResponseEntity.ok(Map.of("message", "Discussion removed by administrator"));
    }
}
