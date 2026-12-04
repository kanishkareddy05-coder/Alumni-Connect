package com.alumniconnect.dto;

import com.alumniconnect.entity.Role;
import java.time.LocalDateTime;

public class ConversationSummaryDto {
    private Long partnerId;
    private String partnerName;
    private Role partnerRole;
    private String partnerHeadline;
    private String partnerProfilePictureUrl;
    private String lastMessage;
    private LocalDateTime lastMessageAt;
    private long unreadCount;

    public Long getPartnerId() {
        return partnerId;
    }

    public void setPartnerId(Long partnerId) {
        this.partnerId = partnerId;
    }

    public String getPartnerName() {
        return partnerName;
    }

    public void setPartnerName(String partnerName) {
        this.partnerName = partnerName;
    }

    public Role getPartnerRole() {
        return partnerRole;
    }

    public void setPartnerRole(Role partnerRole) {
        this.partnerRole = partnerRole;
    }

    public String getPartnerHeadline() {
        return partnerHeadline;
    }

    public void setPartnerHeadline(String partnerHeadline) {
        this.partnerHeadline = partnerHeadline;
    }

    public String getPartnerProfilePictureUrl() {
        return partnerProfilePictureUrl;
    }

    public void setPartnerProfilePictureUrl(String partnerProfilePictureUrl) {
        this.partnerProfilePictureUrl = partnerProfilePictureUrl;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public long getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(long unreadCount) {
        this.unreadCount = unreadCount;
    }
}
