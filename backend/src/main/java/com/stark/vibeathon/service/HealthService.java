package com.stark.vibeathon.service;

import com.stark.vibeathon.dto.DatabaseHealthResponse;
import com.stark.vibeathon.dto.HealthResponse;

public interface HealthService {

    HealthResponse getSystemHealth();

    DatabaseHealthResponse getDatabaseHealth();
}
