package com.agrisupply.dashboard.controller;

import com.agrisupply.common.ApiResponse;
import com.agrisupply.dashboard.model.DashboardSummary;
import com.agrisupply.dashboard.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummary>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success("Dashboard summary retrieved successfully",
                dashboardService.getSummary()));
    }
}
