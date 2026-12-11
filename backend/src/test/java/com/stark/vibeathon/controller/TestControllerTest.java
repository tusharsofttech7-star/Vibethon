package com.stark.vibeathon.controller;

import com.stark.vibeathon.config.CorsConfig;
import com.stark.vibeathon.config.SecurityConfig;
import com.stark.vibeathon.dto.TestEchoRequest;
import com.stark.vibeathon.dto.TestResponse;
import com.stark.vibeathon.exception.GlobalExceptionHandler;
import com.stark.vibeathon.service.TestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = TestController.class,
        excludeAutoConfiguration = SecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class)
)
@AutoConfigureMockMvc(addFilters = false)
@Import({GlobalExceptionHandler.class, CorsConfig.class})
class TestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestService testService;

    @Test
    void getTestAllowsFrontendCorsOrigin() throws Exception {
        when(testService.getTestInfo()).thenReturn(TestResponse.builder()
                .message("RestroDesk backend is online and ready.")
                .application("restrodesk-backend")
                .javaVersion("22.0.1")
                .timestamp(Instant.now())
                .build());

        mockMvc.perform(get("/api/test").header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.application").value("restrodesk-backend"));
    }

    @Test
    void postEchoRejectsBlankMessageWithValidationErrors() throws Exception {
        mockMvc.perform(post("/api/test/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"   \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.validationErrors.message").exists());
    }

    @Test
    void postEchoReturnsEchoedPayload() throws Exception {
        when(testService.echoMessage(any(TestEchoRequest.class))).thenReturn(TestResponse.builder()
                .message("Echo: Hello RestroDesk")
                .application("restrodesk-backend")
                .javaVersion("22.0.1")
                .timestamp(Instant.now())
                .build());

        mockMvc.perform(post("/api/test/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"Hello RestroDesk\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.message").value("Echo: Hello RestroDesk"));
    }
}
