package com.alumniconnect.controller;

import com.alumniconnect.dto.CommentRequest;
import com.alumniconnect.dto.CreateDiscussionRequest;
import com.alumniconnect.dto.DiscussionDto;
import com.alumniconnect.dto.DiscussionReplyDto;
import com.alumniconnect.entity.DiscussionCategory;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.DiscussionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/discussions")
public class DiscussionController {

    private final DiscussionService discussionService;

    public DiscussionController(DiscussionService discussionService) {
        this.discussionService = discussionService;
    }

    @GetMapping
    public ResponseEntity<List<DiscussionDto>> searchDiscussions(
            @RequestParam(required = false) DiscussionCategory category,
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(discussionService.searchDiscussions(category, query));
    }

    @GetMapping("/{discussionId}")
    public ResponseEntity<DiscussionDto> getDiscussion(@PathVariable Long discussionId) {
        return ResponseEntity.ok(discussionService.getDiscussion(discussionId));
    }

    @PostMapping
    public ResponseEntity<DiscussionDto> createDiscussion(@Valid @RequestBody CreateDiscussionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(discussionService.createDiscussion(SecurityUtils.getCurrentUserId(), req));
    }

    @PostMapping("/{discussionId}/replies")
    public ResponseEntity<DiscussionReplyDto> addReply(@PathVariable Long discussionId,
                                                       @Valid @RequestBody CommentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(discussionService.addReply(SecurityUtils.getCurrentUserId(), discussionId, req));
    }

    @DeleteMapping("/{discussionId}")
    public ResponseEntity<Map<String, String>> deleteDiscussion(@PathVariable Long discussionId) {
        discussionService.deleteDiscussion(SecurityUtils.getCurrentUserId(), discussionId);
        return ResponseEntity.ok(Map.of("message", "Discussion deleted"));
    }
}
