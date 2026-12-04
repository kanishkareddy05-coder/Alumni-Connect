package com.alumniconnect.service;

import com.alumniconnect.dto.*;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final ConnectionRepository connectionRepository;
    private final ConnectionRequestRepository connectionRequestRepository;
    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final JobPostingRepository jobPostingRepository;
    private final JobService jobService;
    private final PostRepository postRepository;
    private final PostService postService;

    public DashboardService(UserRepository userRepository,
                            ProfileService profileService,
                            ConnectionRepository connectionRepository,
                            ConnectionRequestRepository connectionRequestRepository,
                            MessageRepository messageRepository,
                            NotificationRepository notificationRepository,
                            JobPostingRepository jobPostingRepository,
                            JobService jobService,
                            PostRepository postRepository,
                            PostService postService) {
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.connectionRepository = connectionRepository;
        this.connectionRequestRepository = connectionRequestRepository;
        this.messageRepository = messageRepository;
        this.notificationRepository = notificationRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.jobService = jobService;
        this.postRepository = postRepository;
        this.postService = postService;
    }

    @Transactional(readOnly = true)
    public StudentDashboardDto getStudentDashboard(Long studentId) {
        User user = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ProfileDto profile = profileService.buildProfileDto(user);

        StudentDashboardDto dto = new StudentDashboardDto();
        dto.setFullName(user.getFullName());
        dto.setProfileCompletionPercentage(profile.getCompletionPercentage());
        dto.setConnectionCount(connectionRepository.countConnectionsForUser(studentId));
        dto.setUnreadMessagesCount(messageRepository.countByReceiverIdAndReadFalse(studentId));
        dto.setUnreadNotificationsCount(notificationRepository.countByUserIdAndReadFalse(studentId));

        List<UserSummaryDto> suggestedAlumni = profileService.searchAlumniDirectory(studentId, null, null, null, null, null)
                .stream()
                .filter(a -> !a.isConnected())
                .limit(5)
                .toList();
        dto.setSuggestedAlumni(suggestedAlumni);

        List<JobPostingDto> activeJobs = jobPostingRepository.searchJobs(null, null, null, JobStatus.ACTIVE)
                .stream()
                .map(j -> jobService.toDto(j, studentId))
                .toList();
        dto.setLatestJobs(activeJobs.stream().limit(5).toList());

        LocalDate today = LocalDate.now();
        List<JobPostingDto> upcoming = activeJobs.stream()
                .filter(j -> j.getApplicationDeadline() != null && !j.getApplicationDeadline().isBefore(today))
                .sorted(Comparator.comparing(JobPostingDto::getApplicationDeadline))
                .limit(5)
                .toList();
        dto.setUpcomingOpportunities(upcoming);

        List<PostDto> recentUpdates = postRepository.findByModerationStatusOrderByCreatedAtDesc(ModerationStatus.VISIBLE)
                .stream()
                .limit(5)
                .map(p -> postService.toDto(p, studentId))
                .toList();
        dto.setRecentUpdates(recentUpdates);

        return dto;
    }

    @Transactional(readOnly = true)
    public AlumniDashboardDto getAlumniDashboard(Long alumniId, NetworkingService networkingService) {
        User user = userRepository.findById(alumniId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        ProfileDto profile = profileService.buildProfileDto(user);

        AlumniDashboardDto dto = new AlumniDashboardDto();
        dto.setFullName(user.getFullName());
        dto.setVerificationStatus(user.getAlumniVerificationStatus());
        dto.setProfileCompletionPercentage(profile.getCompletionPercentage());
        dto.setCurrentCompany(profile.getCurrentCompany());
        dto.setCurrentDesignation(profile.getCurrentDesignation());
        dto.setPendingConnectionRequestsCount(
                connectionRequestRepository.countByReceiverIdAndStatus(alumniId, ConnectionRequestStatus.PENDING));
        dto.setConnectionCount(connectionRepository.countConnectionsForUser(alumniId));
        dto.setPostedJobsCount(jobPostingRepository.countByPostedById(alumniId));
        dto.setUnreadMessagesCount(messageRepository.countByReceiverIdAndReadFalse(alumniId));

        List<ConnectionRequestDto> pendingRequests = networkingService.getIncomingRequests(alumniId);
        dto.setPendingRequests(pendingRequests);
        dto.setStudentNetworkingActivityCount(
                pendingRequests.stream().filter(r -> r.getSenderRole() == Role.STUDENT).count()
                        + connectionRepository.findAllForUser(alumniId).stream()
                        .filter(c -> {
                            User partner = c.getUserOne().getId().equals(alumniId) ? c.getUserTwo() : c.getUserOne();
                            return partner.getRole() == Role.STUDENT;
                        }).count()
        );

        dto.setMyJobPostings(jobPostingRepository.findByPostedByIdOrderByCreatedAtDesc(alumniId)
                .stream()
                .limit(5)
                .map(j -> jobService.toDto(j, alumniId))
                .toList());

        dto.setRecentUpdates(postRepository.findByModerationStatusOrderByCreatedAtDesc(ModerationStatus.VISIBLE)
                .stream()
                .limit(5)
                .map(p -> postService.toDto(p, alumniId))
                .toList());
        return dto;
    }
}
