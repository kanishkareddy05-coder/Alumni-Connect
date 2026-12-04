package com.alumniconnect.service;

import com.alumniconnect.dto.ConversationSummaryDto;
import com.alumniconnect.dto.MessageDto;
import com.alumniconnect.dto.SendMessageRequest;
import com.alumniconnect.dto.UserSummaryDto;
import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.Message;
import com.alumniconnect.entity.NotificationType;
import com.alumniconnect.entity.User;
import com.alumniconnect.exception.BadRequestException;
import com.alumniconnect.exception.ResourceNotFoundException;
import com.alumniconnect.repository.MessageRepository;
import com.alumniconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final NotificationService notificationService;

    public MessageService(MessageRepository messageRepository,
                          UserRepository userRepository,
                          ProfileService profileService,
                          NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.notificationService = notificationService;
    }

    @Transactional
    public MessageDto sendMessage(Long senderId, SendMessageRequest req) {
        if (senderId.equals(req.getReceiverId())) {
            throw new BadRequestException("You cannot send a message to yourself");
        }
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));
        User receiver = userRepository.findById(req.getReceiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

        if (receiver.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new BadRequestException("Cannot message a suspended user");
        }

        Message msg = new Message();
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setContent(req.getContent().trim());
        msg.setRead(false);
        Message saved = messageRepository.save(msg);

        notificationService.createNotification(
                receiver,
                NotificationType.NEW_MESSAGE,
                "New Message from " + sender.getFullName(),
                truncate(saved.getContent(), 120),
                sender.getId()
        );

        return toDto(saved);
    }

    @Transactional
    public List<MessageDto> getConversation(Long currentUserId, Long partnerId) {
        if (currentUserId.equals(partnerId)) {
            throw new BadRequestException("Invalid conversation partner");
        }
        if (!userRepository.existsById(partnerId)) {
            throw new ResourceNotFoundException("User not found");
        }

        // Mark incoming unread messages from this partner as read when opening the thread
        messageRepository.markConversationAsRead(partnerId, currentUserId, LocalDateTime.now());

        return messageRepository.findConversation(currentUserId, partnerId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryDto> getConversations(Long currentUserId) {
        List<Message> allMessages = messageRepository.findAllForUserOrderByCreatedAtDesc(currentUserId);
        Map<Long, ConversationSummaryDto> byPartner = new LinkedHashMap<>();

        for (Message m : allMessages) {
            User partner = m.getSender().getId().equals(currentUserId) ? m.getReceiver() : m.getSender();
            if (!byPartner.containsKey(partner.getId())) {
                UserSummaryDto summary = profileService.toUserSummary(partner, currentUserId);
                ConversationSummaryDto dto = new ConversationSummaryDto();
                dto.setPartnerId(partner.getId());
                dto.setPartnerName(partner.getFullName());
                dto.setPartnerRole(partner.getRole());
                dto.setPartnerHeadline(summary.getHeadline());
                dto.setPartnerProfilePictureUrl(summary.getProfilePictureUrl());
                dto.setLastMessage(m.getContent());
                dto.setLastMessageAt(m.getCreatedAt());
                dto.setUnreadCount(messageRepository.countBySenderIdAndReceiverIdAndReadFalse(partner.getId(), currentUserId));
                byPartner.put(partner.getId(), dto);
            }
        }
        return new ArrayList<>(byPartner.values());
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long currentUserId) {
        return messageRepository.countByReceiverIdAndReadFalse(currentUserId);
    }

    private MessageDto toDto(Message m) {
        MessageDto dto = new MessageDto();
        dto.setId(m.getId());
        dto.setSenderId(m.getSender().getId());
        dto.setSenderName(m.getSender().getFullName());
        dto.setReceiverId(m.getReceiver().getId());
        dto.setReceiverName(m.getReceiver().getFullName());
        dto.setContent(m.getContent());
        dto.setRead(m.isRead());
        dto.setReadAt(m.getReadAt());
        dto.setCreatedAt(m.getCreatedAt());
        return dto;
    }

    private static String truncate(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) return text;
        return text.substring(0, maxLen - 3) + "...";
    }
}
