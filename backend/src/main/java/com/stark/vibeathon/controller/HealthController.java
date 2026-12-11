package com.stark.vibeathon.controller;

import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.DatabaseHealthResponse;
import com.stark.vibeathon.dto.HealthResponse;
import com.stark.vibeathon.service.HealthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthService healthService;

    @GetMapping
    public ResponseEntity<ApiResponse<HealthResponse>> getSystemHealth() {
        HealthResponse health = healthService.getSystemHealth();
        return ResponseEntity.ok(ApiResponse.ok(health, "Application health status retrieved"));
    }

    @GetMapping("/db")
    public ResponseEntity<ApiResponse<DatabaseHealthResponse>> getDatabaseHealth() {
        DatabaseHealthResponse dbHealth = healthService.getDatabaseHealth();
        return ResponseEntity.ok(ApiResponse.ok(dbHealth, "PostgreSQL database connection is healthy"));
    }
}
