package com.ipm.firebase.demo.admin;

import com.google.firebase.auth.FirebaseAuthException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testSetAdminWithBlankUid() throws Exception {
        mockMvc.perform(
                post("/api/admin/set-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uid\":\"\"}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void testSetAdminWithNullUid() throws Exception {
        mockMvc.perform(
                post("/api/admin/set-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void testRemoveAdminWithBlankUid() throws Exception {
        mockMvc.perform(
                post("/api/admin/remove-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"uid\":\"\"}")
        )
        .andExpect(status().isBadRequest());
    }

    @Test
    void testDashboardWithoutToken() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testDashboardWithoutBearerPrefix() throws Exception {
        mockMvc.perform(
                get("/api/admin/dashboard")
                        .header("Authorization", "invalid-token-format")
        )
        .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testDashboardWithInvalidTokenFormat() throws Exception {
        // Token inválido (sin Firebase Admin init, simplemente verificamos que intenta verificar)
        mockMvc.perform(
                get("/api/admin/dashboard")
                        .header("Authorization", "Bearer not-a-real-token")
        )
        .andExpect(status().isInternalServerError()); // Firebase no inicializado en tests
    }
}
