package com.alumniconnect.controller;

import com.alumniconnect.dto.CommentRequest;
import com.alumniconnect.dto.CreatePostRequest;
import com.alumniconnect.dto.PostCommentDto;
import com.alumniconnect.dto.PostDto;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<List<PostDto>> getFeed() {
        return ResponseEntity.ok(postService.getFeed(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ALUMNI','ADMIN')")
    public ResponseEntity<PostDto> createPost(@Valid @RequestBody CreatePostRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.createPost(SecurityUtils.getCurrentUserId(), req));
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<PostDto> toggleLike(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.toggleLike(SecurityUtils.getCurrentUserId(), postId));
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<PostCommentDto> addComment(@PathVariable Long postId,
                                                     @Valid @RequestBody CommentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(postService.addComment(SecurityUtils.getCurrentUserId(), postId, req));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Map<String, String>> deletePost(@PathVariable Long postId) {
        postService.deletePost(SecurityUtils.getCurrentUserId(), postId);
        return ResponseEntity.ok(Map.of("message", "Post deleted"));
    }
}
