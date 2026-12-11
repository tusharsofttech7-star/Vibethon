package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.DatabaseHealthResponse;
import com.stark.vibeathon.dto.HealthResponse;
import com.stark.vibeathon.exception.DatabaseConnectionException;
import com.stark.vibeathon.repository.DatabaseHealthRepository;
import com.stark.vibeathon.repository.DatabaseHealthRepository.DatabaseMetadataSnapshot;
import com.stark.vibeathon.service.HealthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
public class HealthServiceImpl implements HealthService {

    private final DatabaseHealthRepository databaseHealthRepository;
    private final String applicationName;

    public HealthServiceImpl(
            DatabaseHealthRepository databaseHealthRepository,
            @Value("${spring.application.name:vibeathon-backend}") String applicationName
    ) {
        this.databaseHealthRepository = databaseHealthRepository;
        this.applicationName = applicationName;
    }

    @Override
    public HealthResponse getSystemHealth() {
        DatabaseHealthResponse dbHealth;
        String overallStatus = "UP";
        try {
            dbHealth = getDatabaseHealth();
        } catch (DatabaseConnectionException | DataAccessException ex) {
            log.warn("Database health check failed during system health probe: {}", ex.getMessage());
            overallStatus = "DEGRADED";
            dbHealth = DatabaseHealthResponse.builder()
                    .status("DOWN")
                    .database("Vibethon")
                    .jpaActive(false)
                    .responseTimeMs(-1L)
                    .build();
        }

        return HealthResponse.builder()
                .status(overallStatus)
                .application(applicationName)
                .javaVersion(System.getProperty("java.version"))
                .timestamp(Instant.now())
                .database(dbHealth)
                .build();
    }

    @Override
    public DatabaseHealthResponse getDatabaseHealth() {
        try {
            DatabaseMetadataSnapshot snapshot = databaseHealthRepository.checkDatabaseConnectivity();
            return DatabaseHealthResponse.builder()
                    .status("UP")
                    .database(snapshot.database())
                    .schema(snapshot.schema())
                    .databaseProduct(snapshot.productName())
                    .databaseVersion(snapshot.productVersion())
                    .jpaActive(snapshot.jpaActive())
                    .responseTimeMs(snapshot.responseTimeMs())
                    .build();
        } catch (RuntimeException ex) {
            throw new DatabaseConnectionException("PostgreSQL health check failed", ex);
        }
    }
}
