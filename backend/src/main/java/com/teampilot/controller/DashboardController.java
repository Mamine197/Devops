package com.teampilot.controller;

import com.teampilot.dto.DashboardDtos.DashboardResponse;
import com.teampilot.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> getDashboard(@PathVariable Long projectId, Authentication auth) {
        return ResponseEntity.ok(dashboardService.getDashboard(projectId, auth.getName()));
    }
}
