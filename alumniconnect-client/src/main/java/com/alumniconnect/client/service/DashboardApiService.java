package com.alumniconnect.client.service;

import com.alumniconnect.client.model.AlumniDashboardDto;
import com.alumniconnect.client.model.StudentDashboardDto;

public class DashboardApiService {
    private final ApiClient api = ApiClient.getInstance();

    public StudentDashboardDto getStudentDashboard() throws Exception {
        return api.get("/api/dashboard/student", StudentDashboardDto.class);
    }

    public AlumniDashboardDto getAlumniDashboard() throws Exception {
        return api.get("/api/dashboard/alumni", AlumniDashboardDto.class);
    }
}
