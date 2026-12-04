package com.alumniconnect.client.service;

import com.alumniconnect.client.model.JobApplicationDto;
import com.alumniconnect.client.model.JobPostingDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JobApiService {
    private final ApiClient api = ApiClient.getInstance();

    public List<JobPostingDto> searchJobs(String title, String company, String location, String status) throws Exception {
        List<String> params = new ArrayList<>();
        if (title != null && !title.isBlank()) params.add("title=" + ApiClient.encodeParam(title.trim()));
        if (company != null && !company.isBlank()) params.add("company=" + ApiClient.encodeParam(company.trim()));
        if (location != null && !location.isBlank()) params.add("location=" + ApiClient.encodeParam(location.trim()));
        if (status != null && !status.isBlank() && !"ALL".equals(status)) params.add("status=" + ApiClient.encodeParam(status));
        String query = params.isEmpty() ? "" : "?" + String.join("&", params);
        return api.get("/api/jobs" + query, new TypeReference<>() {});
    }

    public List<JobPostingDto> getMyJobs() throws Exception {
        return api.get("/api/jobs/mine", new TypeReference<>() {});
    }

    public JobPostingDto createJob(Map<String, Object> payload) throws Exception {
        return api.post("/api/jobs", payload, JobPostingDto.class);
    }

    public JobPostingDto updateJob(Long jobId, Map<String, Object> payload) throws Exception {
        return api.put("/api/jobs/" + jobId, payload, JobPostingDto.class);
    }

    public void deleteJob(Long jobId) throws Exception {
        api.delete("/api/jobs/" + jobId, Map.class);
    }

    public JobApplicationDto applyToJob(Long jobId, String coverNote, String portfolioUrl) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("coverNote", coverNote);
        body.put("resumeOrPortfolioUrl", portfolioUrl);
        return api.post("/api/jobs/" + jobId + "/apply", body, JobApplicationDto.class);
    }

    public List<JobApplicationDto> getApplicationsForJob(Long jobId) throws Exception {
        return api.get("/api/jobs/" + jobId + "/applications", new TypeReference<>() {});
    }

    public List<JobApplicationDto> getMyApplications() throws Exception {
        return api.get("/api/jobs/applications/mine", new TypeReference<>() {});
    }
}
