package com.alumniconnect.service;

import com.alumniconnect.dto.CommentRequest;
import com.alumniconnect.dto.CreatePostRequest;
import com.alumniconnect.dto.PostCommentDto;
import com.alumniconnect.dto.PostDto;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.ForbiddenException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.PostCommentRepository;
import com.alumniconnect.repository.PostLikeRepository;
import com.alumniconnect.repository.PostRepository;
import com.alumniconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final PostCommentRepository postCommentRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final NotificationService notificationService;

    public PostService(PostRepository postRepository,
                       PostLikeRepository postLikeRepository,
                       PostCommentRepository postCommentRepository,
                       UserRepository userRepository,
                       ProfileService profileService,
                       NotificationService notificationService) {
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.postCommentRepository = postCommentRepository;
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.notificationService = notificationService;
    }

    @Transactional
    public PostDto createPost(Long userId, CreatePostRequest req) {
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (author.getRole() != Role.ALUMNI && author.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only Alumni or Administrators can publish professional updates");
        }

        Post post = new Post();
        post.setAuthor(author);
        post.setCategory(req.getCategory());
        post.setTitle(req.getTitle() != null && !req.getTitle().isBlank() ? req.getTitle().trim() : null);
        post.setContent(req.getContent().trim());
        post.setModerationStatus(ModerationStatus.VISIBLE);
        Post saved = postRepository.save(post);
        return toDto(saved, userId);
    }

    @Transactional(readOnly = true)
    public List<PostDto> getFeed(Long currentUserId) {
        return postRepository.findByModerationStatusOrderByCreatedAtDesc(ModerationStatus.VISIBLE)
                .stream()
                .map(p -> toDto(p, currentUserId))
                .toList();
    }

    @Transactional
    public PostDto toggleLike(Long userId, Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        var existing = postLikeRepository.findByPostIdAndUserId(postId, userId);
        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
        } else {
            PostLike like = new PostLike();
            like.setPost(post);
            like.setUser(user);
            postLikeRepository.save(like);

            if (!post.getAuthor().getId().equals(userId)) {
                notificationService.createNotification(
                        post.getAuthor(),
                        NotificationType.POST_LIKE,
                        "New Post Like",
                        user.getFullName() + " liked your professional update.",
                        post.getId()
                );
            }
        }
        return toDto(post, userId);
    }

    @Transactional
    public PostCommentDto addComment(Long userId, Long postId, CommentRequest req) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        PostComment comment = new PostComment();
        comment.setPost(post);
        comment.setAuthor(author);
        comment.setContent(req.getContent().trim());
        PostComment saved = postCommentRepository.save(comment);

        if (!post.getAuthor().getId().equals(userId)) {
            notificationService.createNotification(
                    post.getAuthor(),
                    NotificationType.POST_COMMENT,
                    "New Comment on Your Post",
                    author.getFullName() + " commented on your update.",
                    post.getId()
            );
        }
        return toCommentDto(saved);
    }

    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));
        User actor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!post.getAuthor().getId().equals(userId) && actor.getRole() != Role.ADMIN) {
            throw new ForbiddenException("You can only delete your own posts");
        }
        postLikeRepository.deleteByPostId(postId);
        postCommentRepository.deleteByPostId(postId);
        postRepository.delete(post);
    }

    public PostDto toDto(Post p, Long currentUserId) {
        UserSummaryDto authorSummary = profileService.toUserSummary(p.getAuthor(), currentUserId);
        PostDto dto = new PostDto();
        dto.setId(p.getId());
        dto.setAuthorId(p.getAuthor().getId());
        dto.setAuthorName(p.getAuthor().getFullName());
        dto.setAuthorRole(p.getAuthor().getRole());
        dto.setAuthorHeadline(authorSummary.getHeadline());
        dto.setAuthorVerificationStatus(p.getAuthor().getAlumniVerificationStatus());
        dto.setCategory(p.getCategory());
        dto.setTitle(p.getTitle());
        dto.setContent(p.getContent());
        dto.setModerationStatus(p.getModerationStatus());
        dto.setLikeCount(postLikeRepository.countByPostId(p.getId()));
        dto.setLikedByCurrentUser(currentUserId != null && postLikeRepository.existsByPostIdAndUserId(p.getId(), currentUserId));
        List<PostCommentDto> comments = postCommentRepository.findByPostIdOrderByCreatedAtAsc(p.getId())
                .stream()
                .map(this::toCommentDto)
                .toList();
        dto.setCommentCount(comments.size());
        dto.setComments(comments);
        dto.setCreatedAt(p.getCreatedAt());
        dto.setUpdatedAt(p.getUpdatedAt());
        return dto;
    }

    private PostCommentDto toCommentDto(PostComment c) {
        PostCommentDto dto = new PostCommentDto();
        dto.setId(c.getId());
        dto.setPostId(c.getPost().getId());
        dto.setAuthorId(c.getAuthor().getId());
        dto.setAuthorName(c.getAuthor().getFullName());
        dto.setAuthorRole(c.getAuthor().getRole());
        dto.setContent(c.getContent());
        dto.setCreatedAt(c.getCreatedAt());
        return dto;
    }
}
