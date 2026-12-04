package com.alumniconnect.service;

import com.alumniconnect.dto.CommentRequest;
import com.alumniconnect.dto.CreateDiscussionRequest;
import com.alumniconnect.dto.DiscussionDto;
import com.alumniconnect.dto.DiscussionReplyDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.ForbiddenException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.DiscussionReplyRepository;
import com.alumniconnect.repository.DiscussionRepository;
import com.alumniconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DiscussionService {

    private final DiscussionRepository discussionRepository;
    private final DiscussionReplyRepository replyRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public DiscussionService(DiscussionRepository discussionRepository,
                             DiscussionReplyRepository replyRepository,
                             UserRepository userRepository,
                             NotificationService notificationService) {
        this.discussionRepository = discussionRepository;
        this.replyRepository = replyRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public DiscussionDto createDiscussion(Long userId, CreateDiscussionRequest req) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Discussion d = new Discussion();
        d.setAuthor(author);
        d.setCategory(req.getCategory());
        d.setTitle(req.getTitle().trim());
        d.setContent(req.getContent().trim());
        d.setModerationStatus(ModerationStatus.VISIBLE);
        Discussion saved = discussionRepository.save(d);
        return toDto(saved, true);
    }

    @Transactional(readOnly = true)
    public List<DiscussionDto> searchDiscussions(DiscussionCategory category, String query) {
        String q = (query == null || query.isBlank()) ? null : query.trim();
        return discussionRepository.searchVisibleDiscussions(category, q)
                .stream()
                .map(d -> toDto(d, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public DiscussionDto getDiscussion(Long discussionId) {
        Discussion d = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion topic not found"));
        if (d.getModerationStatus() != ModerationStatus.VISIBLE) {
            throw new ResourceNotFoundException("Discussion topic is not available");
        }
        return toDto(d, true);
    }

    @Transactional
    public DiscussionReplyDto addReply(Long userId, Long discussionId, CommentRequest req) {
        Discussion d = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion topic not found"));
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        DiscussionReply reply = new DiscussionReply();
        reply.setDiscussion(d);
        reply.setAuthor(author);
        reply.setContent(req.getContent().trim());
        DiscussionReply saved = replyRepository.save(reply);

        if (!d.getAuthor().getId().equals(userId)) {
            notificationService.createNotification(
                    d.getAuthor(),
                    NotificationType.DISCUSSION_REPLY,
                    "New Reply in Discussion",
                    author.getFullName() + " replied to '" + d.getTitle() + "'.",
                    d.getId()
            );
        }
        return toReplyDto(saved);
    }

    @Transactional
    public void deleteDiscussion(Long userId, Long discussionId) {
        Discussion d = discussionRepository.findById(discussionId)
                .orElseThrow(() -> new ResourceNotFoundException("Discussion topic not found"));
        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!d.getAuthor().getId().equals(userId) && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You can only delete your own discussions");
        }
        replyRepository.deleteByDiscussionId(discussionId);
        discussionRepository.delete(d);
    }

    private DiscussionDto toDto(Discussion d, boolean includeReplies) {
        DiscussionDto dto = new DiscussionDto();
        dto.setId(d.getId());
        dto.setAuthorId(d.getAuthor().getId());
        dto.setAuthorName(d.getAuthor().getFullName());
        dto.setAuthorRole(d.getAuthor().getRole());
        dto.setCategory(d.getCategory());
        dto.setTitle(d.getTitle());
        dto.setContent(d.getContent());
        dto.setModerationStatus(d.getModerationStatus());
        dto.setCreatedAt(d.getCreatedAt());
        dto.setUpdatedAt(d.getUpdatedAt());
        if (includeReplies) {
            List<DiscussionReplyDto> replies = replyRepository.findByDiscussionIdOrderByCreatedAtAsc(d.getId())
                    .stream()
                    .map(this::toReplyDto)
                    .toList();
            dto.setReplies(replies);
            dto.setReplyCount(replies.size());
        } else {
            dto.setReplyCount(replyRepository.countByDiscussionId(d.getId()));
            dto.setReplies(List.of());
        }
        return dto;
    }

    private DiscussionReplyDto toReplyDto(DiscussionReply r) {
        DiscussionReplyDto dto = new DiscussionReplyDto();
        dto.setId(r.getId());
        dto.setDiscussionId(r.getDiscussion().getId());
        dto.setAuthorId(r.getAuthor().getId());
        dto.setAuthorName(r.getAuthor().getFullName());
        dto.setAuthorRole(r.getAuthor().getRole());
        dto.setContent(r.getContent());
        dto.setCreatedAt(r.getCreatedAt());
        return dto;
    }
}
