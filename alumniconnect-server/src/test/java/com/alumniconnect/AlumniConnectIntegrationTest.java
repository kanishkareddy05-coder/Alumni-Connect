package com.alumniconnect;

import com.alumniconnect.dto.*;
import com.alumniconnect.entity.*;
import com.alumniconnect.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AlumniConnectIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DiscussionReplyRepository discussionReplyRepository;

    @Autowired
    private DiscussionRepository discussionRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private PostCommentRepository postCommentRepository;

    @Autowired
    private PostLikeRepository postLikeRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @Autowired
    private ConnectionRepository connectionRepository;

    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private AlumniProfileRepository alumniProfileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;

    @BeforeEach
    void setup() throws Exception {
        reportRepository.deleteAll();
        notificationRepository.deleteAll();
        discussionReplyRepository.deleteAll();
        discussionRepository.deleteAll();
        messageRepository.deleteAll();
        postCommentRepository.deleteAll();
        postLikeRepository.deleteAll();
        postRepository.deleteAll();
        jobApplicationRepository.deleteAll();
        jobPostingRepository.deleteAll();
        connectionRepository.deleteAll();
        connectionRequestRepository.deleteAll();
        studentProfileRepository.deleteAll();
        alumniProfileRepository.deleteAll();
        userRepository.deleteAll();

        User admin = new User();
        admin.setFullName("Test Admin");
        admin.setEmail("admin@test.edu");
        admin.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin.setRole(Role.ADMIN);
        admin.setDepartment("Administration");
        admin.setGraduationYear(2010);
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setAlumniVerificationStatus(AlumniVerificationStatus.NOT_APPLICABLE);
        userRepository.save(admin);

        adminToken = loginAndGetToken("admin@test.edu", "AdminPass@123");
    }

    @Test
    void registrationLoginAndSecurityConstraintsWork() throws Exception {
        // Unauthenticated protected endpoint must fail with 401
        mockMvc.perform(get("/api/profiles/me"))
                .andExpect(status().isUnauthorized());

        // Mismatched password validation
        RegisterRequest badReg = buildRegister("Riya Student", "riya@test.edu", "Pass@123", "Mismatch@123",
                Role.STUDENT, "Computer Science", 2026);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badReg)))
                .andExpect(status().isBadRequest());

        // Successful student registration
        RegisterRequest studentReg = buildRegister("Riya Student", "riya@test.edu", "Pass@123", "Pass@123",
                Role.STUDENT, "Computer Science", 2026);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentReg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.alumniVerificationStatus").value("NOT_APPLICABLE"))
                .andExpect(jsonPath("$.token").isNotEmpty());

        // Verify BCrypt password is stored hashed, never plain text
        User saved = userRepository.findByEmailIgnoreCase("riya@test.edu").orElseThrow();
        assertNotEquals("Pass@123", saved.getPasswordHash());
        assertTrue(passwordEncoder.matches("Pass@123", saved.getPasswordHash()));

        // Duplicate email prevention
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentReg)))
                .andExpect(status().isConflict());

        // Login with valid credentials
        String studentToken = loginAndGetToken("riya@test.edu", "Pass@123");

        // Student cannot access admin endpoints
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Logout revokes token
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/profiles/me")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void profileSearchNetworkingJobsMessagingAndDiscussionsWorkEndToEnd() throws Exception {
        // Register Alumni & Student
        AuthResponse alumniAuth = registerUser("Karan Alumni", "karan@alumni.edu", "Pass@123",
                Role.ALUMNI, "Computer Science", 2020);
        assertEquals(AlumniVerificationStatus.PENDING, alumniAuth.getAlumniVerificationStatus());

        AuthResponse studentAuth = registerUser("Meera Student", "meera@student.edu", "Pass@123",
                Role.STUDENT, "Computer Science", 2026);

        AuthResponse otherStudentAuth = registerUser("Dev Student", "dev@student.edu", "Pass@123",
                Role.STUDENT, "Mechanical", 2025);

        // Admin verifies alumni
        mockMvc.perform(post("/api/admin/users/" + alumniAuth.getUserId() + "/verify")
                        .param("status", "VERIFIED")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alumniVerificationStatus").value("VERIFIED"));

        // Alumni updates profile
        UpdateProfileRequest alumniUpdate = new UpdateProfileRequest();
        alumniUpdate.setFullName("Karan Alumni");
        alumniUpdate.setDepartment("Computer Science");
        alumniUpdate.setGraduationYear(2020);
        alumniUpdate.setInstitution("NIT Campus");
        alumniUpdate.setCurrentCompany("Google");
        alumniUpdate.setCurrentDesignation("Senior Engineer");
        alumniUpdate.setIndustry("Software");
        alumniUpdate.setSkills("Java, Spring Boot, MySQL");
        alumniUpdate.setLocation("Bengaluru");
        alumniUpdate.setAvailableForMentorship(true);

        mockMvc.perform(put("/api/profiles/me")
                        .header("Authorization", "Bearer " + alumniAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alumniUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentCompany").value("Google"))
                .andExpect(jsonPath("$.completionPercentage", greaterThan(50)));

        // Alumni search by company & skill
        mockMvc.perform(get("/api/profiles/alumni")
                        .param("company", "Google")
                        .param("skill", "Java")
                        .header("Authorization", "Bearer " + studentAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fullName").value("Karan Alumni"));

        // Student sends connection request to Alumni
        SendConnectionRequest connReq = new SendConnectionRequest();
        connReq.setReceiverId(alumniAuth.getUserId());
        connReq.setMessage("Would love mentorship on Java backend roles.");

        MvcResult reqRes = mockMvc.perform(post("/api/connections/requests")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(connReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ConnectionRequestDto createdReq = objectMapper.readValue(reqRes.getResponse().getContentAsString(), ConnectionRequestDto.class);

        // Duplicate request rejected
        mockMvc.perform(post("/api/connections/requests")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(connReq)))
                .andExpect(status().isConflict());

        // Alumni accepts connection request
        mockMvc.perform(post("/api/connections/requests/" + createdReq.getId() + "/accept")
                        .header("Authorization", "Bearer " + alumniAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(studentAuth.getUserId()));

        // Student sees connection
        mockMvc.perform(get("/api/connections")
                        .header("Authorization", "Bearer " + studentAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Alumni posts job; Student cannot post job
        JobPostingRequest jobReq = new JobPostingRequest();
        jobReq.setJobTitle("Backend Java Intern");
        jobReq.setCompanyName("Google");
        jobReq.setJobDescription("Work on distributed Java services.");
        jobReq.setLocation("Bengaluru");
        jobReq.setEmploymentType(EmploymentType.INTERNSHIP);
        jobReq.setRequiredSkills("Java 21, Spring Boot");
        jobReq.setApplicationDeadline(LocalDate.now().plusDays(15));

        mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isForbidden());

        MvcResult jobRes = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + alumniAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        JobPostingDto createdJob = objectMapper.readValue(jobRes.getResponse().getContentAsString(), JobPostingDto.class);

        // Student applies to job
        JobApplicationRequest appReq = new JobApplicationRequest();
        appReq.setCoverNote("Excited to contribute!");
        mockMvc.perform(post("/api/jobs/" + createdJob.getId() + "/apply")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appReq)))
                .andExpect(status().isCreated());

        // Messaging privacy & persistence
        SendMessageRequest msgReq = new SendMessageRequest();
        msgReq.setReceiverId(alumniAuth.getUserId());
        msgReq.setContent("Hello Karan, thanks for connecting!");
        mockMvc.perform(post("/api/messages")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msgReq)))
                .andExpect(status().isCreated());

        // Alumni sees unread count 1 before reading
        mockMvc.perform(get("/api/messages/unread-count")
                        .header("Authorization", "Bearer " + alumniAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1));

        // Other student cannot read Meera-Karan conversation
        mockMvc.perform(get("/api/messages/conversations/" + alumniAuth.getUserId())
                        .header("Authorization", "Bearer " + otherStudentAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Alumni reads conversation -> unread count drops to 0
        mockMvc.perform(get("/api/messages/conversations/" + studentAuth.getUserId())
                        .header("Authorization", "Bearer " + alumniAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/messages/unread-count")
                        .header("Authorization", "Bearer " + alumniAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));

        // Professional Update Post + Like + Comment
        CreatePostRequest postReq = new CreatePostRequest();
        postReq.setCategory(PostCategory.CAREER_ACHIEVEMENT);
        postReq.setTitle("New Milestone");
        postReq.setContent("Excited to mentor students this semester!");

        MvcResult postRes = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + alumniAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postReq)))
                .andExpect(status().isCreated())
                .andReturn();
        PostDto createdPost = objectMapper.readValue(postRes.getResponse().getContentAsString(), PostDto.class);

        mockMvc.perform(post("/api/posts/" + createdPost.getId() + "/like")
                        .header("Authorization", "Bearer " + studentAuth.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.likeCount").value(1));

        // Discussion + Reply + Report + Admin Dashboard stats
        CreateDiscussionRequest discReq = new CreateDiscussionRequest();
        discReq.setCategory(DiscussionCategory.CAREER_GUIDANCE);
        discReq.setTitle("Preparing for Backend Interviews");
        discReq.setContent("What core Java topics should we prioritize?");

        MvcResult discRes = mockMvc.perform(post("/api/discussions")
                        .header("Authorization", "Bearer " + studentAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(discReq)))
                .andExpect(status().isCreated())
                .andReturn();
        DiscussionDto createdDisc = objectMapper.readValue(discRes.getResponse().getContentAsString(), DiscussionDto.class);

        CommentRequest replyReq = new CommentRequest();
        replyReq.setContent("Focus on concurrency, collections, and SQL indexing.");
        mockMvc.perform(post("/api/discussions/" + createdDisc.getId() + "/replies")
                        .header("Authorization", "Bearer " + alumniAuth.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(replyReq)))
                .andExpect(status().isCreated());

        // Admin dashboard reflects real database counts
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(4))
                .andExpect(jsonPath("$.totalStudents").value(2))
                .andExpect(jsonPath("$.totalAlumni").value(1))
                .andExpect(jsonPath("$.activeJobPostings").value(1))
                .andExpect(jsonPath("$.totalDiscussionPosts").value(1));
    }

    @Test
    void moderationSuspensionCascadingDeletesAndNotificationsWork() throws Exception {
        AuthResponse alumni = registerUser("Neha Alumni", "neha@alumni.edu", "Pass@123",
                Role.ALUMNI, "Information Technology", 2018);
        AuthResponse student = registerUser("Rohan Student", "rohan@student.edu", "Pass@123",
                Role.STUDENT, "Information Technology", 2026);

        // Student updates profile
        UpdateProfileRequest studentUpdate = new UpdateProfileRequest();
        studentUpdate.setFullName("Rohan Student");
        studentUpdate.setDepartment("Information Technology");
        studentUpdate.setGraduationYear(2026);
        studentUpdate.setInstitution("NIT Campus");
        studentUpdate.setCurrentAcademicYear("3rd Year");
        studentUpdate.setCourse("B.Tech IT");
        studentUpdate.setSkills("Java, JavaFX, SQL");
        studentUpdate.setTechnicalInterests("Backend Systems");
        studentUpdate.setCareerInterests("Internships");

        mockMvc.perform(put("/api/profiles/me")
                        .header("Authorization", "Bearer " + student.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(studentUpdate)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.course").value("B.Tech IT"))
                .andExpect(jsonPath("$.completionPercentage", greaterThan(70)));

        // Alumni creates a post; student likes, comments, and reports it
        CreatePostRequest postReq = new CreatePostRequest();
        postReq.setCategory(PostCategory.GENERAL);
        postReq.setTitle("Test Post");
        postReq.setContent("Post content for moderation test");
        MvcResult postRes = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + alumni.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postReq)))
                .andExpect(status().isCreated())
                .andReturn();
        PostDto post = objectMapper.readValue(postRes.getResponse().getContentAsString(), PostDto.class);

        mockMvc.perform(post("/api/posts/" + post.getId() + "/like")
                        .header("Authorization", "Bearer " + student.getToken()))
                .andExpect(status().isOk());

        CommentRequest commentReq = new CommentRequest();
        commentReq.setContent("Great post!");
        mockMvc.perform(post("/api/posts/" + post.getId() + "/comments")
                        .header("Authorization", "Bearer " + student.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(commentReq)))
                .andExpect(status().isCreated());

        // Alumni received notifications for like and comment; mark one and all as read
        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount", greaterThanOrEqualTo(2)));

        mockMvc.perform(post("/api/notifications/read-all")
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notifications/unread-count")
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0));

        // Report post and admin approves removal -> post disappears from feed
        CreateReportRequest reportReq = new CreateReportRequest();
        reportReq.setTargetType(ReportTargetType.POST);
        reportReq.setTargetId(post.getId());
        reportReq.setReason("Off-topic content");
        MvcResult repRes = mockMvc.perform(post("/api/reports")
                        .header("Authorization", "Bearer " + student.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reportReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ReportDto report = objectMapper.readValue(repRes.getResponse().getContentAsString(), ReportDto.class);

        ResolveReportRequest resolveReq = new ResolveReportRequest();
        resolveReq.setApproveRemoval(true);
        resolveReq.setResolutionNote("Removed by moderator");
        mockMvc.perform(post("/api/admin/reports/" + report.getId() + "/resolve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resolveReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED_REMOVED"));

        mockMvc.perform(get("/api/posts")
                        .header("Authorization", "Bearer " + student.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Alumni can delete own post even when it has likes and comments
        mockMvc.perform(delete("/api/posts/" + post.getId())
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk());

        // Discussion with reply can be deleted by owner, not by other user
        CreateDiscussionRequest discReq = new CreateDiscussionRequest();
        discReq.setCategory(DiscussionCategory.TECHNICAL_DISCUSSIONS);
        discReq.setTitle("Spring Data JPA Cascade");
        discReq.setContent("How to handle child deletions?");
        MvcResult discRes = mockMvc.perform(post("/api/discussions")
                        .header("Authorization", "Bearer " + student.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(discReq)))
                .andExpect(status().isCreated())
                .andReturn();
        DiscussionDto disc = objectMapper.readValue(discRes.getResponse().getContentAsString(), DiscussionDto.class);

        CommentRequest replyReq = new CommentRequest();
        replyReq.setContent("Clean up child rows in service transaction.");
        mockMvc.perform(post("/api/discussions/" + disc.getId() + "/replies")
                        .header("Authorization", "Bearer " + alumni.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(replyReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/discussions/" + disc.getId())
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/discussions/" + disc.getId())
                        .header("Authorization", "Bearer " + student.getToken()))
                .andExpect(status().isOk());

        // Job edit, apply, view applicants, and cascade delete
        JobPostingRequest jobReq = new JobPostingRequest();
        jobReq.setJobTitle("Java Developer");
        jobReq.setCompanyName("Acme Corp");
        jobReq.setJobDescription("Build REST APIs.");
        jobReq.setLocation("Pune");
        jobReq.setEmploymentType(EmploymentType.FULL_TIME);
        jobReq.setApplicationDeadline(LocalDate.now().plusDays(10));
        MvcResult jRes = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + alumni.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(jobReq)))
                .andExpect(status().isCreated())
                .andReturn();
        JobPostingDto job = objectMapper.readValue(jRes.getResponse().getContentAsString(), JobPostingDto.class);

        JobApplicationRequest appReq = new JobApplicationRequest();
        appReq.setCoverNote("Interested!");
        mockMvc.perform(post("/api/jobs/" + job.getId() + "/apply")
                        .header("Authorization", "Bearer " + student.getToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/jobs/" + job.getId() + "/applications")
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/api/jobs/" + job.getId())
                        .header("Authorization", "Bearer " + alumni.getToken()))
                .andExpect(status().isOk());

        // Admin suspends student account -> login fails -> reactivates -> login succeeds
        mockMvc.perform(post("/api/admin/users/" + student.getUserId() + "/status")
                        .param("status", "SUSPENDED")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("SUSPENDED"));

        LoginRequest loginReq = new LoginRequest();
        loginReq.setEmail("rohan@student.edu");
        loginReq.setPassword("Pass@123");
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/admin/users/" + student.getUserId() + "/status")
                        .param("status", "ACTIVE")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountStatus").value("ACTIVE"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk());
    }

    private AuthResponse registerUser(String name, String email, String pass,
                                      Role role, String dept, int gradYear) throws Exception {
        RegisterRequest req = buildRegister(name, email, pass, pass, role, dept, gradYear);
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(res.getResponse().getContentAsString(), AuthResponse.class);
    }

    private String loginAndGetToken(String email, String pass) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(pass);
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readValue(res.getResponse().getContentAsString(), AuthResponse.class).getToken();
    }

    private RegisterRequest buildRegister(String name, String email, String pass, String confirm,
                                          Role role, String dept, int year) {
        RegisterRequest req = new RegisterRequest();
        req.setFullName(name);
        req.setEmail(email);
        req.setPassword(pass);
        req.setConfirmPassword(confirm);
        req.setRole(role);
        req.setDepartment(dept);
        req.setGraduationYear(year);
        return req;
    }
}
