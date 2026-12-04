package com.alumniconnect.controller;

import com.alumniconnect.dto.ConversationSummaryDto;
import com.alumniconnect.dto.MessageDto;
import com.alumniconnect.dto.SendMessageRequest;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping
    public ResponseEntity<MessageDto> sendMessage(@Valid @RequestBody SendMessageRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessage(SecurityUtils.getCurrentUserId(), req));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummaryDto>> getConversations() {
        return ResponseEntity.ok(messageService.getConversations(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/conversations/{partnerId}")
    public ResponseEntity<List<MessageDto>> getConversation(@PathVariable Long partnerId) {
        return ResponseEntity.ok(messageService.getConversation(SecurityUtils.getCurrentUserId(), partnerId));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> unreadCount() {
        return ResponseEntity.ok(Map.of("unreadCount", messageService.getUnreadCount(SecurityUtils.getCurrentUserId())));
    }
}
