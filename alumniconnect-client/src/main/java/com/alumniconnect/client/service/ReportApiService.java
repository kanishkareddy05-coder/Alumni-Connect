package com.alumniconnect.client.service;

import com.alumniconnect.client.model.ReportDto;

import java.util.Map;

public class ReportApiService {
    private final ApiClient api = ApiClient.getInstance();

    public ReportDto submitReport(String targetType, Long targetId, String reason, String details) throws Exception {
        return api.post("/api/reports",
                Map.of(
                        "targetType", targetType,
                        "targetId", targetId,
                        "reason", reason,
                        "details", details != null ? details : ""
                ),
                ReportDto.class);
    }
}
