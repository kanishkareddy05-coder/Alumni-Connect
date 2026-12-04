package com.alumniconnect.controller;

import com.alumniconnect.dto.ConnectionDto;
import com.alumniconnect.dto.ConnectionRequestDto;
import com.alumniconnect.dto.SendConnectionRequest;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.NetworkingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/connections")
public class NetworkingController {

    private final NetworkingService networkingService;

    public NetworkingController(NetworkingService networkingService) {
        this.networkingService = networkingService;
    }

    @PostMapping("/requests")
    public ResponseEntity<ConnectionRequestDto> sendRequest(@Valid @RequestBody SendConnectionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(networkingService.sendConnectionRequest(SecurityUtils.getCurrentUserId(), req));
    }

    @GetMapping("/requests/incoming")
    public ResponseEntity<List<ConnectionRequestDto>> incomingRequests() {
        return ResponseEntity.ok(networkingService.getIncomingRequests(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/requests/outgoing")
    public ResponseEntity<List<ConnectionRequestDto>> outgoingRequests() {
        return ResponseEntity.ok(networkingService.getOutgoingRequests(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/requests/{requestId}/accept")
    public ResponseEntity<ConnectionDto> acceptRequest(@PathVariable Long requestId) {
        return ResponseEntity.ok(networkingService.acceptRequest(SecurityUtils.getCurrentUserId(), requestId));
    }

    @PostMapping("/requests/{requestId}/reject")
    public ResponseEntity<Map<String, String>> rejectRequest(@PathVariable Long requestId) {
        networkingService.rejectRequest(SecurityUtils.getCurrentUserId(), requestId);
        return ResponseEntity.ok(Map.of("message", "Connection request rejected"));
    }

    @GetMapping
    public ResponseEntity<List<ConnectionDto>> myConnections() {
        return ResponseEntity.ok(networkingService.getConnections(SecurityUtils.getCurrentUserId()));
    }

    @DeleteMapping("/{connectionId}")
    public ResponseEntity<Map<String, String>> removeConnection(@PathVariable Long connectionId) {
        networkingService.removeConnection(SecurityUtils.getCurrentUserId(), connectionId);
        return ResponseEntity.ok(Map.of("message", "Connection removed"));
    }
}
