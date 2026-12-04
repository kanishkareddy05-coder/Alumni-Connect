package com.alumniconnect.controller;

import com.alumniconnect.dto.AlumniDashboardDto;
import com.alumniconnect.dto.StudentDashboardDto;
import com.alumniconnect.security.SecurityUtils;
import com.alumniconnect.service.DashboardService;
import com.alumniconnect.service.NetworkingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final NetworkingService networkingService;

    public DashboardController(DashboardService dashboardService,
                               NetworkingService networkingService) {
        this.dashboardService = dashboardService;
        this.networkingService = networkingService;
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentDashboardDto> studentDashboard() {
        return ResponseEntity.ok(dashboardService.getStudentDashboard(SecurityUtils.getCurrentUserId()));
    }

    @GetMapping("/alumni")
    @PreAuthorize("hasRole('ALUMNI')")
    public ResponseEntity<AlumniDashboardDto> alumniDashboard() {
        return ResponseEntity.ok(dashboardService.getAlumniDashboard(SecurityUtils.getCurrentUserId(), networkingService));
    }
}
