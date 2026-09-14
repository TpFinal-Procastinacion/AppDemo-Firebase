package com.ipm.firebase.demo.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TokenVerifierService tokenVerifierService;

    @Test
    void healthShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/auth/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    void verifyShouldReturn400WhenTokenBlank() throws Exception {
        VerifyTokenRequest body = new VerifyTokenRequest(" ");

        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void verifyShouldReturnDecodedData() throws Exception {
        VerifyTokenRequest body = new VerifyTokenRequest("valid-token");
        VerifyTokenResponse response = new VerifyTokenResponse(
                true,
                "uid-123",
                "user@test.com",
                2000000000L,
                java.util.Map.of("role", "student")
        );
        when(tokenVerifierService.verify(anyString())).thenReturn(response);

        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.uid").value("uid-123"))
                .andExpect(jsonPath("$.email").value("user@test.com"));
    }

    @Test
    void verifyShouldAcceptBearerHeaderWhenBodyMissing() throws Exception {
    VerifyTokenResponse response = new VerifyTokenResponse(
        true,
        "uid-from-header",
        "header@test.com",
        2000000000L,
        java.util.Map.of("role", "api")
    );
    when(tokenVerifierService.verify(anyString())).thenReturn(response);

    mockMvc.perform(post("/api/auth/verify")
            .header("Authorization", "Bearer token-from-header"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uid").value("uid-from-header"));
    }

    @Test
    void verifyShouldReturn500WhenFirebaseNotInitialized() throws Exception {
        VerifyTokenRequest body = new VerifyTokenRequest("any-token");
        when(tokenVerifierService.verify(anyString())).thenThrow(new IllegalStateException("Default FirebaseApp is not initialized"));

        mockMvc.perform(post("/api/auth/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.valid").value("false"))
                .andExpect(jsonPath("$.error").exists());
    }
}
