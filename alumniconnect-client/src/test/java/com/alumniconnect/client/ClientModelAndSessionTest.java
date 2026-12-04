package com.alumniconnect.client;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.model.AdminDashboardDto;
import com.alumniconnect.client.model.AuthResponse;
import com.alumniconnect.client.model.DiscussionDto;
import com.alumniconnect.client.model.JobPostingDto;
import com.alumniconnect.client.model.NotificationDto;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ClientModelAndSessionTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @AfterEach
    void cleanup() {
        AppSession.getInstance().clear();
        AppSession.getInstance().setBaseUrl("http://localhost:8080");
    }

    @Test
    void appSessionManagesAuthState() {
        AppSession session = AppSession.getInstance();
        session.clear();
        assertFalse(session.isAuthenticated());

        AuthResponse auth = new AuthResponse();
        auth.setToken("sample-jwt-token");
        auth.setUserId(42L);
        auth.setFullName("Aarav Patel");
        auth.setEmail("aarav@student.edu");
        auth.setRole("STUDENT");
        auth.setDepartment("Computer Science");
        auth.setGraduationYear(2026);
        auth.setAccountStatus("ACTIVE");
        auth.setAlumniVerificationStatus("NOT_APPLICABLE");

        session.setAuthSession(
                auth.getToken(), auth.getUserId(), auth.getFullName(), auth.getEmail(),
                auth.getRole(), auth.getDepartment(), auth.getGraduationYear(),
                auth.getAccountStatus(), auth.getAlumniVerificationStatus());
        assertTrue(session.isAuthenticated());
        assertEquals(42L, session.getUserId());
        assertEquals("STUDENT", session.getRole());

        session.clear();
        assertFalse(session.isAuthenticated());
        assertNull(session.getToken());
    }

    @Test
    void dtoDeserializationHandlesServerPayloads() throws Exception {
        String jobJson = """
                {
                  "id": 7,
                  "postedById": 2,
                  "postedByName": "Ananya Verma",
                  "jobTitle": "Backend Intern",
                  "companyName": "Google",
                  "location": "Bengaluru",
                  "employmentType": "INTERNSHIP",
                  "applicationDeadline": "2027-01-15",
                  "status": "ACTIVE",
                  "applicationCount": 3,
                  "alreadyApplied": true
                }
                """;
        JobPostingDto job = mapper.readValue(jobJson, JobPostingDto.class);
        assertEquals("Backend Intern", job.getJobTitle());
        assertEquals(LocalDate.of(2027, 1, 15), job.getApplicationDeadline());
        assertTrue(job.isAlreadyApplied());

        String discJson = """
                {
                  "id": 11,
                  "authorId": 4,
                  "authorName": "Aarav Patel",
                  "authorRole": "STUDENT",
                  "category": "CAREER_GUIDANCE",
                  "title": "System Design Prep",
                  "content": "Where should I begin?",
                  "replyCount": 1,
                  "replies": [
                    {
                      "id": 21,
                      "discussionId": 11,
                      "authorId": 2,
                      "authorName": "Ananya Verma",
                      "authorRole": "ALUMNI",
                      "content": "Start with fundamentals."
                    }
                  ]
                }
                """;
        DiscussionDto disc = mapper.readValue(discJson, DiscussionDto.class);
        assertEquals("System Design Prep", disc.getTitle());
        assertEquals(1, disc.getReplies().size());
        assertEquals("Ananya Verma", disc.getReplies().get(0).getAuthorName());

        String notifJson = """
                {
                  "id": 5,
                  "type": "NEW_MESSAGE",
                  "title": "New Message",
                  "message": "Hello!",
                  "referenceId": 2,
                  "read": false
                }
                """;
        NotificationDto notif = mapper.readValue(notifJson, NotificationDto.class);
        assertFalse(notif.isRead());
        assertEquals("NEW_MESSAGE", notif.getType());

        String adminJson = """
                {
                  "totalUsers": 10,
                  "totalStudents": 6,
                  "totalAlumni": 3,
                  "pendingAlumniVerifications": 1,
                  "activeJobPostings": 4,
                  "totalDiscussionPosts": 5,
                  "pendingReportsCount": 2
                }
                """;
        AdminDashboardDto admin = mapper.readValue(adminJson, AdminDashboardDto.class);
        assertEquals(10, admin.getTotalUsers());
        assertEquals(1, admin.getPendingAlumniVerifications());
    }
}
