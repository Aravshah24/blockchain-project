package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.service.DashboardService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats(Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Dashboard stats", Instant.now(), dashboardService.getStats(authentication.getName())));
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> transactions(@RequestParam(defaultValue = "5") int limit, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Transaction history", Instant.now(), dashboardService.getTransactionHistory(limit, authentication.getName())));
    }

    @GetMapping("/activities")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> activities(@RequestParam(defaultValue = "5") int limit, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Recent activities", Instant.now(), dashboardService.getActivities(limit, authentication.getName())));
    }

    @GetMapping("/charts")
    public ResponseEntity<ApiResponse<Map<String, Object>>> charts(Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Chart data", Instant.now(), dashboardService.getChartData(authentication.getName())));
    }
}
