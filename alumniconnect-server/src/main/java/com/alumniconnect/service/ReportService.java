package com.alumniconnect.service;

import com.alumniconnect.dto.CreateReportRequest;
import com.alumniconnect.dto.ReportDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final DiscussionRepository discussionRepository;
    private final DiscussionReplyRepository discussionReplyRepository;
    private final JobPostingRepository jobPostingRepository;

    public ReportService(ReportRepository reportRepository,
                         UserRepository userRepository,
                         PostRepository postRepository,
                         DiscussionRepository discussionRepository,
                         DiscussionReplyRepository discussionReplyRepository,
                         JobPostingRepository jobPostingRepository) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
        this.discussionRepository = discussionRepository;
        this.discussionReplyRepository = discussionReplyRepository;
        this.jobPostingRepository = jobPostingRepository;
    }

    @Transactional
    public ReportDto submitReport(Long reporterId, CreateReportRequest req) {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        validateTargetExists(req.getTargetType(), req.getTargetId());

        Report report = new Report();
        report.setReporter(reporter);
        report.setTargetType(req.getTargetType());
        report.setTargetId(req.getTargetId());
        report.setReason(req.getReason().trim());
        report.setDetails(req.getDetails() != null && !req.getDetails().isBlank() ? req.getDetails().trim() : null);
        report.setStatus(ReportStatus.PENDING);

        Report saved = reportRepository.save(report);
        return toDto(saved);
    }

    private void validateTargetExists(ReportTargetType targetType, Long targetId) {
        boolean exists = switch (targetType) {
            case POST -> postRepository.existsById(targetId);
            case DISCUSSION -> discussionRepository.existsById(targetId);
            case DISCUSSION_REPLY -> discussionReplyRepository.existsById(targetId);
            case JOB_POSTING -> jobPostingRepository.existsById(targetId);
            case USER -> userRepository.existsById(targetId);
        };
        if (!exists) {
            throw new ResourceNotFoundException("Reported " + targetType + " with id " + targetId + " was not found");
        }
    }

    public ReportDto toDto(Report r) {
        ReportDto dto = new ReportDto();
        dto.setId(r.getId());
        dto.setReporterId(r.getReporter().getId());
        dto.setReporterName(r.getReporter().getFullName());
        dto.setTargetType(r.getTargetType());
        dto.setTargetId(r.getTargetId());
        dto.setTargetSummary(resolveSummary(r.getTargetType(), r.getTargetId()));
        dto.setReason(r.getReason());
        dto.setDetails(r.getDetails());
        dto.setStatus(r.getStatus());
        dto.setReviewedByName(r.getReviewedBy() != null ? r.getReviewedBy().getFullName() : null);
        dto.setResolutionNote(r.getResolutionNote());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }

    private String resolveSummary(ReportTargetType type, Long id) {
        return switch (type) {
            case POST -> postRepository.findById(id)
                    .map(p -> "Post by " + p.getAuthor().getFullName() + ": " + truncate(p.getContent(), 60))
                    .orElse("Deleted Post #" + id);
            case DISCUSSION -> discussionRepository.findById(id)
                    .map(d -> "Discussion: " + truncate(d.getTitle(), 60))
                    .orElse("Deleted Discussion #" + id);
            case DISCUSSION_REPLY -> discussionReplyRepository.findById(id)
                    .map(dr -> "Reply by " + dr.getAuthor().getFullName() + ": " + truncate(dr.getContent(), 60))
                    .orElse("Deleted Reply #" + id);
            case JOB_POSTING -> jobPostingRepository.findById(id)
                    .map(j -> "Job: " + j.getJobTitle() + " @ " + j.getCompanyName())
                    .orElse("Deleted Job #" + id);
            case USER -> userRepository.findById(id)
                    .map(u -> "User: " + u.getFullName() + " (" + u.getEmail() + ")")
                    .orElse("Deleted User #" + id);
        };
    }

    private static String truncate(String s, int max) {
        if (s == null || s.length() <= max) return s == null ? "" : s;
        return s.substring(0, max - 3) + "...";
    }
}
