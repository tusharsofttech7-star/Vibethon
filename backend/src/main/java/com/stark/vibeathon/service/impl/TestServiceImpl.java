package com.stark.vibeathon.service.impl;

import com.stark.vibeathon.dto.TestEchoRequest;
import com.stark.vibeathon.dto.TestResponse;
import com.stark.vibeathon.service.TestService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TestServiceImpl implements TestService {

    private final String applicationName;

    public TestServiceImpl(@Value("${spring.application.name:restrodesk-backend}") String applicationName) {
        this.applicationName = applicationName;
    }

    @Override
    public TestResponse getTestInfo() {
        return TestResponse.builder()
                .message("RestroDesk Spring Boot backend is online and ready.")
                .application(applicationName)
                .javaVersion(System.getProperty("java.version"))
                .timestamp(Instant.now())
                .build();
    }

    @Override
    public TestResponse echoMessage(TestEchoRequest request) {
        return TestResponse.builder()
                .message("Echo: " + request.getMessage().trim())
                .application(applicationName)
                .javaVersion(System.getProperty("java.version"))
                .timestamp(Instant.now())
                .build();
    }
}
