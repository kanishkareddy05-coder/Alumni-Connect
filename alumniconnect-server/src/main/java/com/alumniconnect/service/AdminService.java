package com.alumniconnect.service;

import com.alumniconnect.dto.AdminDashboardDto;
import com.alumniconnect.dto.ReportDto;
import com.alumniconnect.dto.ResolveReportRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.BadRequestException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final JobPostingRepository jobPostingRepository;
    private final DiscussionRepository discussionRepository;
    private final PostRepository postRepository;
    private final DiscussionReplyRepository discussionReplyRepository;
    private final ReportRepository reportRepository;
    private final ProfileService profileService;
    private final ReportService reportService;
    private final NotificationService notificationService;

    public AdminService(UserRepository userRepository,
                        JobPostingRepository jobPostingRepository,
                        DiscussionRepository discussionRepository,
                        PostRepository postRepository,
                        DiscussionReplyRepository discussionReplyRepository,
                        ReportRepository reportRepository,
                        ProfileService profileService,
                        ReportService reportService,
                        NotificationService notificationService) {
        this.userRepository = userRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.discussionRepository = discussionRepository;
        this.postRepository = postRepository;
        this.discussionReplyRepository = discussionReplyRepository;
        this.reportRepository = reportRepository;
        this.profileService = profileService;
        this.reportService = reportService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardDto getAdminDashboard(Long adminId) {
        AdminDashboardDto dto = new AdminDashboardDto();
        dto.setTotalUsers(userRepository.count());
        dto.setTotalStudents(userRepository.countByRole(Role.STUDENT));
        dto.setTotalAlumni(userRepository.countByRole(Role.ALUMNI));
        dto.setPendingAlumniVerifications(
                userRepository.countByRoleAndAlumniVerificationStatus(Role.ALUMNI, AlumniVerificationStatus.PENDING));
        dto.setActiveJobPostings(jobPostingRepository.countByStatus(JobStatus.ACTIVE));
        dto.setTotalDiscussionPosts(discussionRepository.countByModerationStatus(ModerationStatus.VISIBLE));
        dto.setPendingReportsCount(reportRepository.countByStatus(ReportStatus.PENDING));

        List<UserSummaryDto> pendingAlumni = userRepository.findByRoleOrderByCreatedAtDesc(Role.ALUMNI)
                .stream()
                .filter(u -> u.getAlumniVerificationStatus() == AlumniVerificationStatus.PENDING)
                .map(u -> profileService.toUserSummary(u, adminId))
                .toList();
        dto.setPendingVerifications(pendingAlumni);

        dto.setPendingReports(reportRepository.findByStatusOrderByCreatedAtDesc(ReportStatus.PENDING)
                .stream()
                .map(reportService::toDto)
                .toList());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> getAllUsers(Long adminId) {
        return userRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(u -> profileService.toUserSummary(u, adminId))
                .toList();
    }

    @Transactional
    public UserSummaryDto verifyAlumni(Long adminId, Long targetUserId, AlumniVerificationStatus status) {
        if (status != AlumniVerificationStatus.VERIFIED && status != AlumniVerificationStatus.REJECTED) {
            throw new BadRequestException("Verification status must be VERIFIED or REJECTED");
        }
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (target.getRole() != Role.ALUMNI) {
            throw new BadRequestException("Only ALUMNI accounts can be verified");
        }
        target.setAlumniVerificationStatus(status);
        User saved = userRepository.save(target);

        notificationService.createNotification(
                saved,
                NotificationType.ALUMNI_VERIFIED,
                status == AlumniVerificationStatus.VERIFIED ? "Alumni Profile Verified" : "Alumni Verification Update",
                status == AlumniVerificationStatus.VERIFIED
                        ? "Your alumni account has been verified by an administrator."
                        : "Your alumni verification was marked as rejected. Please update your profile details.",
                saved.getId()
        );
        return profileService.toUserSummary(saved, adminId);
    }

    @Transactional
    public UserSummaryDto updateAccountStatus(Long adminId, Long targetUserId, AccountStatus status) {
        if (adminId.equals(targetUserId)) {
            throw new BadRequestException("You cannot suspend or modify your own active admin session");
        }
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        target.setAccountStatus(status);
        User saved = userRepository.save(target);

        notificationService.createNotification(
                saved,
                NotificationType.ACCOUNT_NOTICE,
                "Account Status Updated",
                "Your account status has been set to " + status + ".",
                saved.getId()
        );
        return profileService.toUserSummary(saved, adminId);
    }

    @Transactional(readOnly = true)
    public List<ReportDto> getAllReports(ReportStatus status) {
        List<Report> reports = status != null
                ? reportRepository.findByStatusOrderByCreatedAtDesc(status)
                : reportRepository.findAllWithUsersOrderByCreatedAtDesc();
        return reports.stream().map(reportService::toDto).toList();
    }

    @Transactional
    public ReportDto resolveReport(Long adminId, Long reportId, ResolveReportRequest req) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));

        if (req.isApproveRemoval()) {
            applyContentModeration(report.getTargetType(), report.getTargetId());
            report.setStatus(ReportStatus.APPROVED_REMOVED);
        } else {
            report.setStatus(ReportStatus.REJECTED);
        }
        report.setReviewedBy(admin);
        report.setResolutionNote(req.getResolutionNote());
        Report saved = reportRepository.save(report);

        notificationService.createNotification(
                report.getReporter(),
                NotificationType.REPORT_UPDATE,
                "Report Reviewed",
                "Your report #" + report.getId() + " was " + (req.isApproveRemoval() ? "approved and actioned." : "dismissed."),
                report.getId()
        );

        return reportService.toDto(saved);
    }

    private void applyContentModeration(ReportTargetType targetType, Long targetId) {
        switch (targetType) {
            case POST -> postRepository.findById(targetId).ifPresent(p -> {
                p.setModerationStatus(ModerationStatus.REMOVED);
                postRepository.save(p);
            });
            case DISCUSSION -> discussionRepository.findById(targetId).ifPresent(d -> {
                d.setModerationStatus(ModerationStatus.REMOVED);
                discussionRepository.save(d);
            });
            case DISCUSSION_REPLY -> discussionReplyRepository.findById(targetId)
                    .ifPresent(discussionReplyRepository::delete);
            case JOB_POSTING -> jobPostingRepository.findById(targetId).ifPresent(j -> {
                j.setStatus(JobStatus.CLOSED);
                jobPostingRepository.save(j);
            });
            case USER -> userRepository.findById(targetId).ifPresent(u -> {
                if (u.getRole() != Role.ADMIN) {
                    u.setAccountStatus(AccountStatus.SUSPENDED);
                    userRepository.save(u);
                }
            });
        }
    }
}
