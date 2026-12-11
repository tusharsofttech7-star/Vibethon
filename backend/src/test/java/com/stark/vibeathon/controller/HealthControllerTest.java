package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.SecurityConfig;
import com.stark.vibeathon.dto.DatabaseHealthResponse;
import com.stark.vibeathon.dto.HealthResponse;
import com.stark.vibeathon.exception.DatabaseConnectionException;
import com.stark.vibeathon.exception.GlobalExceptionHandler;
import com.stark.vibeathon.service.HealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = HealthController.class,
        excludeAutoConfiguration = SecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class)
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private HealthService healthService;

    @Test
    void getSystemHealthReturnsUp() throws Exception {
        DatabaseHealthResponse db = DatabaseHealthResponse.builder()
                .status("UP")
                .database("Vibethon")
                .schema("public")
                .databaseProduct("PostgreSQL")
                .databaseVersion("16")
                .jpaActive(true)
                .responseTimeMs(3L)
                .build();

        HealthResponse health = HealthResponse.builder()
                .status("UP")
                .application("restrodesk-backend")
                .javaVersion("22.0.1")
                .timestamp(Instant.now())
                .database(db)
                .build();

        when(healthService.getSystemHealth()).thenReturn(health);

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.database.database").value("Vibethon"));
    }

    @Test
    void getDatabaseHealthReturns503WhenUnavailable() throws Exception {
        when(healthService.getDatabaseHealth())
                .thenThrow(new DatabaseConnectionException("Database down", new RuntimeException("timeout")));

        mockMvc.perform(get("/api/health/db"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.status").value(503));
    }
}
