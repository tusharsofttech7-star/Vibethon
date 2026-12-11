package com.stark.vibeathon;

import com.stark.vibeathon.dto.DatabaseHealthResponse;
import com.stark.vibeathon.service.HealthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class VibeathonApplicationTests {

    @Autowired
    private HealthService healthService;

    @Test
    void contextLoadsAndDatabaseIsReachable() {
        DatabaseHealthResponse dbHealth = healthService.getDatabaseHealth();
        assertThat(dbHealth.getStatus()).isEqualTo("UP");
        assertThat(dbHealth.getDatabase()).isEqualTo("Vibethon");
        assertThat(dbHealth.isJpaActive()).isTrue();
    }
}
