package com.teampilot;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String loginAndGetToken(String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new LoginPayload(email, password));
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    @Test
    void loginFailsWithWrongPassword() throws Exception {
        String body = objectMapper.writeValueAsString(new LoginPayload("admin@teampilot.ai", "wrongpass"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointRejectsAnonymous() throws Exception {
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanManageUsersAndDisabledUserCannotLogin() throws Exception {
        String adminToken = loginAndGetToken("admin@teampilot.ai", "Admin123!");
        String memberToken = loginAndGetToken("jad@teampilot.ai", "Member123!");

        // Member cannot list users
        mockMvc.perform(get("/api/users")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());

        // Admin creates a new user
        String newUserJson = """
                {"name":"Test User","email":"temp@teampilot.ai","password":"Temp123!","role":"MEMBER"}
                """;
        MvcResult created = mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newUserJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("temp@teampilot.ai"))
                .andReturn();
        long userId = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Admin deactivates user
        mockMvc.perform(patch("/api/users/" + userId + "/active?active=false")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // Deactivated user cannot login
        String loginBody = objectMapper.writeValueAsString(new LoginPayload("temp@teampilot.ai", "Temp123!"));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meEndpointReturnsCurrentUser() throws Exception {
        String token = loginAndGetToken("sarah@teampilot.ai", "Chef123!");
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("sarah@teampilot.ai"))
                .andExpect(jsonPath("$.role").value("PROJECT_MANAGER"));
    }

    private record LoginPayload(String email, String password) {}
}
