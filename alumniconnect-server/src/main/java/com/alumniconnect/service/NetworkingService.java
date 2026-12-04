package com.alumniconnect.service;

import com.alumniconnect.dto.ConnectionDto;
import com.alumniconnect.dto.ConnectionRequestDto;
import com.alumniconnect.dto.SendConnectionRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.*;
import com.alumniconnect.exception.BadRequestException;
import com.alumniconnect.exception.DuplicateResourceException;
import com.alumniconnect.exception.ForbiddenException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.ConnectionRepository;
import com.alumniconnect.repository.ConnectionRequestRepository;
import com.alumniconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NetworkingService {

    private final UserRepository userRepository;
    private final ConnectionRequestRepository connectionRequestRepository;
    private final ConnectionRepository connectionRepository;
    private final ProfileService profileService;
    private final NotificationService notificationService;

    public NetworkingService(UserRepository userRepository,
                             ConnectionRequestRepository connectionRequestRepository,
                             ConnectionRepository connectionRepository,
                             ProfileService profileService,
                             NotificationService notificationService) {
        this.userRepository = userRepository;
        this.connectionRequestRepository = connectionRequestRepository;
        this.connectionRepository = connectionRepository;
        this.profileService = profileService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ConnectionRequestDto sendConnectionRequest(Long senderId, SendConnectionRequest req) {
        if (senderId.equals(req.getReceiverId())) {
            throw new BadRequestException("You cannot send a connection request to yourself");
        }
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        User receiver = userRepository.findById(req.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));

        if (receiver.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new BadRequestException("Cannot connect with a suspended account");
        }

        long minId = Math.min(senderId, receiver.getId());
        long maxId = Math.max(senderId, receiver.getId());
        if (connectionRepository.existsByUserOneIdAndUserTwoId(minId, maxId)) {
            throw new DuplicateResourceException("You are already connected with " + receiver.getFullName());
        }

        if (connectionRequestRepository.findPendingBetween(senderId, receiver.getId()).isPresent()) {
            throw new DuplicateResourceException("A pending connection request already exists between you and " + receiver.getFullName());
        }

        ConnectionRequest cr = new ConnectionRequest();
        cr.setSender(sender);
        cr.setReceiver(receiver);
        cr.setMessage(req.getMessage() != null && !req.getMessage().isBlank() ? req.getMessage().trim() : null);
        cr.setStatus(ConnectionRequestStatus.PENDING);
        ConnectionRequest saved = connectionRequestRepository.save(cr);

        notificationService.createNotification(
                receiver,
                NotificationType.CONNECTION_REQUEST,
                "New Connection Request",
                sender.getFullName() + " wants to connect with you.",
                saved.getId()
        );

        return toRequestDto(saved);
    }

    @Transactional
    public ConnectionDto acceptRequest(Long userId, Long requestId) {
        ConnectionRequest cr = connectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Connection request not found"));
        if (!cr.getReceiver().getId().equals(userId)) {
            throw new ForbiddenException("Only the recipient can accept a connection request");
        }
        if (cr.getStatus() != ConnectionRequestStatus.PENDING) {
            throw new BadRequestException("This connection request has already been processed");
        }

        cr.setStatus(ConnectionRequestStatus.ACCEPTED);
        connectionRequestRepository.save(cr);

        User u1 = cr.getSender().getId() < cr.getReceiver().getId() ? cr.getSender() : cr.getReceiver();
        User u2 = cr.getSender().getId() < cr.getReceiver().getId() ? cr.getReceiver() : cr.getSender();

        Connection connection = connectionRepository.findByCanonicalPair(u1.getId(), u2.getId())
                .orElseGet(() -> {
                    Connection c = new Connection();
                    c.setUserOne(u1);
                    c.setUserTwo(u2);
                    return connectionRepository.save(c);
                });

        notificationService.createNotification(
                cr.getSender(),
                NotificationType.CONNECTION_ACCEPTED,
                "Connection Request Accepted",
                cr.getReceiver().getFullName() + " accepted your connection request.",
                connection.getId()
        );

        return toConnectionDto(connection, userId);
    }

    @Transactional
    public void rejectRequest(Long userId, Long requestId) {
        ConnectionRequest cr = connectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Connection request not found"));
        if (!cr.getReceiver().getId().equals(userId) && !cr.getSender().getId().equals(userId)) {
            throw new ForbiddenException("You are not authorized to modify this connection request");
        }
        if (cr.getStatus() != ConnectionRequestStatus.PENDING) {
            throw new BadRequestException("Connection request is not pending");
        }
        cr.setStatus(ConnectionRequestStatus.REJECTED);
        connectionRequestRepository.save(cr);
    }

    @Transactional(readOnly = true)
    public List<ConnectionRequestDto> getIncomingRequests(Long userId) {
        return connectionRequestRepository.findIncomingByStatus(userId, ConnectionRequestStatus.PENDING)
                .stream()
                .map(this::toRequestDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConnectionRequestDto> getOutgoingRequests(Long userId) {
        return connectionRequestRepository.findOutgoingByStatus(userId, ConnectionRequestStatus.PENDING)
                .stream()
                .map(this::toRequestDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConnectionDto> getConnections(Long userId) {
        return connectionRepository.findAllForUser(userId)
                .stream()
                .map(c -> toConnectionDto(c, userId))
                .toList();
    }

    @Transactional
    public void removeConnection(Long userId, Long connectionId) {
        Connection conn = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Connection not found"));
        if (!conn.getUserOne().getId().equals(userId) && !conn.getUserTwo().getId().equals(userId)) {
            throw new ForbiddenException("You are not part of this connection");
        }
        connectionRepository.delete(conn);
    }

    private ConnectionRequestDto toRequestDto(ConnectionRequest cr) {
        UserSummaryDto senderSummary = profileService.toUserSummary(cr.getSender(), null);
        ConnectionRequestDto dto = new ConnectionRequestDto();
        dto.setId(cr.getId());
        dto.setSenderId(cr.getSender().getId());
        dto.setSenderName(cr.getSender().getFullName());
        dto.setSenderEmail(cr.getSender().getEmail());
        dto.setSenderRole(cr.getSender().getRole());
        dto.setSenderDepartment(cr.getSender().getDepartment());
        dto.setSenderGraduationYear(cr.getSender().getGraduationYear());
        dto.setSenderHeadline(senderSummary.getHeadline());
        dto.setReceiverId(cr.getReceiver().getId());
        dto.setReceiverName(cr.getReceiver().getFullName());
        dto.setMessage(cr.getMessage());
        dto.setStatus(cr.getStatus());
        dto.setCreatedAt(cr.getCreatedAt());
        return dto;
    }

    private ConnectionDto toConnectionDto(Connection c, Long currentUserId) {
        User partner = c.getUserOne().getId().equals(currentUserId) ? c.getUserTwo() : c.getUserOne();
        UserSummaryDto summary = profileService.toUserSummary(partner, currentUserId);
        ConnectionDto dto = new ConnectionDto();
        dto.setConnectionId(c.getId());
        dto.setUserId(partner.getId());
        dto.setFullName(partner.getFullName());
        dto.setEmail(partner.getEmail());
        dto.setRole(partner.getRole());
        dto.setDepartment(partner.getDepartment());
        dto.setGraduationYear(partner.getGraduationYear());
        dto.setAlumniVerificationStatus(partner.getAlumniVerificationStatus());
        dto.setHeadline(summary.getHeadline());
        dto.setCompany(summary.getCompany());
        dto.setLocation(summary.getLocation());
        dto.setProfilePictureUrl(summary.getProfilePictureUrl());
        dto.setConnectedSince(c.getCreatedAt());
        return dto;
    }
}
