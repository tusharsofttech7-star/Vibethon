package com.stark.vibeathon.controller;

import com.stark.vibeathon.dto.ApiResponse;
import com.stark.vibeathon.dto.TestEchoRequest;
import com.stark.vibeathon.dto.TestResponse;
import com.stark.vibeathon.service.TestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    @GetMapping
    public ResponseEntity<ApiResponse<TestResponse>> getTest() {
        TestResponse response = testService.getTestInfo();
        return ResponseEntity.ok(ApiResponse.ok(response, "Test endpoint responded successfully"));
    }

    @PostMapping("/echo")
    public ResponseEntity<ApiResponse<TestResponse>> echo(@Valid @RequestBody TestEchoRequest request) {
        TestResponse response = testService.echoMessage(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Echo payload processed successfully"));
    }
}
