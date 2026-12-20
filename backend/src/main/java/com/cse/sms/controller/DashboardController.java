package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.DashboardStatsResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Role-aware dashboard statistics endpoint. */
@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Role-aware dashboard statistics")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    @Operation(summary = "Get dashboard stats", description = "Returns counters scoped to the authenticated Admin, Teacher, or Student.")
    public ApiResponse<DashboardStatsResponse> stats(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getStats(principal));
    }
}
