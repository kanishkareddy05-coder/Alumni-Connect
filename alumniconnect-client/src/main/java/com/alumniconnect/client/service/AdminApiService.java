package com.alumniconnect.client.service;

import com.alumniconnect.client.model.AdminDashboardDto;
import com.alumniconnect.client.model.ReportDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

public class AdminApiService {
    private final ApiClient api = ApiClient.getInstance();

    public AdminDashboardDto getDashboard() throws Exception {
        return api.get("/api/admin/dashboard", AdminDashboardDto.class);
    }

    public List<UserSummaryDto> getAllUsers() throws Exception {
        return api.get("/api/admin/users", new TypeReference<>() {});
    }

    public UserSummaryDto verifyAlumni(Long userId, String status) throws Exception {
        return api.post("/api/admin/users/" + userId + "/verify?status=" + status, Map.of(), UserSummaryDto.class);
    }

    public UserSummaryDto updateAccountStatus(Long userId, String status) throws Exception {
        return api.post("/api/admin/users/" + userId + "/status?status=" + status, Map.of(), UserSummaryDto.class);
    }

    public List<ReportDto> getReports(String status) throws Exception {
        String q = (status != null && !status.isBlank() && !"ALL".equals(status)) ? "?status=" + status : "";
        return api.get("/api/admin/reports" + q, new TypeReference<>() {});
    }

    public ReportDto resolveReport(Long reportId, boolean approveRemoval, String note) throws Exception {
        return api.post("/api/admin/reports/" + reportId + "/resolve",
                Map.of("approveRemoval", approveRemoval, "resolutionNote", note != null ? note : ""),
                ReportDto.class);
    }

    public void removeJob(Long jobId) throws Exception {
        api.delete("/api/admin/jobs/" + jobId, Map.class);
    }

    public void removePost(Long postId) throws Exception {
        api.delete("/api/admin/posts/" + postId, Map.class);
    }

    public void removeDiscussion(Long discussionId) throws Exception {
        api.delete("/api/admin/discussions/" + discussionId, Map.class);
    }
}
