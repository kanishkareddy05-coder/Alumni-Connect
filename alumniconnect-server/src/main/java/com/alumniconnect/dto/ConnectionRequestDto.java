package com.alumniconnect.dto;

import com.alumniconnect.entity.ConnectionRequestStatus;
import com.alumniconnect.entity.Role;
import java.time.LocalDateTime;

public class ConnectionRequestDto {
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderEmail;
    private Role senderRole;
    private String senderDepartment;
    private Integer senderGraduationYear;
    private String senderHeadline;
    private Long receiverId;
    private String receiverName;
    private String message;
    private ConnectionRequestStatus status;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public Role getSenderRole() {
        return senderRole;
    }

    public void setSenderRole(Role senderRole) {
        this.senderRole = senderRole;
    }

    public String getSenderDepartment() {
        return senderDepartment;
    }

    public void setSenderDepartment(String senderDepartment) {
        this.senderDepartment = senderDepartment;
    }

    public Integer getSenderGraduationYear() {
        return senderGraduationYear;
    }

    public void setSenderGraduationYear(Integer senderGraduationYear) {
        this.senderGraduationYear = senderGraduationYear;
    }

    public String getSenderHeadline() {
        return senderHeadline;
    }

    public void setSenderHeadline(String senderHeadline) {
        this.senderHeadline = senderHeadline;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ConnectionRequestStatus getStatus() {
        return status;
    }

    public void setStatus(ConnectionRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
