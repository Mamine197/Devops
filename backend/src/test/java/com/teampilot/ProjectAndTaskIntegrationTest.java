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
class ProjectAndTaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void projectLifecycleAndTaskKanbanPermissions() throws Exception {
        String pmToken = login("sarah@teampilot.ai", "Chef123!");
        String jadToken = login("jad@teampilot.ai", "Member123!");
        String mouadToken = login("mouad@teampilot.ai", "Member123!");

        // Member cannot create a project
        mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + jadToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Unauthorized Project\"}"))
                .andExpect(status().isForbidden());

        // PM creates a project
        MvcResult projectRes = mockMvc.perform(post("/api/projects")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Nouveau Projet\",\"description\":\"Test\",\"status\":\"ACTIVE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nouveau Projet"))
                .andReturn();
        long projectId = objectMapper.readTree(projectRes.getResponse().getContentAsString()).get("id").asLong();

        // Non-member (jad) cannot access project yet
        mockMvc.perform(get("/api/projects/" + projectId)
                        .header("Authorization", "Bearer " + jadToken))
                .andExpect(status().isForbidden());

        // Find Jad's user id via directory
        MvcResult dirRes = mockMvc.perform(get("/api/users/directory")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andReturn();
        long jadId = -1;
        for (JsonNode u : objectMapper.readTree(dirRes.getResponse().getContentAsString())) {
            if ("jad@teampilot.ai".equals(u.get("email").asText())) {
                jadId = u.get("id").asLong();
            }
        }

        // PM adds Jad as member
        mockMvc.perform(post("/api/projects/" + projectId + "/members/" + jadId)
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memberCount").value(2));

        // Now Jad can view project
        mockMvc.perform(get("/api/projects/" + projectId)
                        .header("Authorization", "Bearer " + jadToken))
                .andExpect(status().isOk());

        // PM creates task assigned to Jad
        String taskBody = "{\"title\":\"Implementer API\",\"priority\":\"HIGH\",\"assigneeId\":" + jadId + ",\"status\":\"TODO\"}";
        MvcResult taskRes = mockMvc.perform(post("/api/projects/" + projectId + "/tasks")
                        .header("Authorization", "Bearer " + pmToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskBody))
                .andExpect(status().isCreated())
                .andReturn();
        long taskId = objectMapper.readTree(taskRes.getResponse().getContentAsString()).get("id").asLong();

        // Jad (assignee) can update status to IN_PROGRESS
        mockMvc.perform(patch("/api/tasks/" + taskId + "/status")
                        .header("Authorization", "Bearer " + jadToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Mouad (not member/assignee) cannot update status
        mockMvc.perform(patch("/api/tasks/" + taskId + "/status")
                        .header("Authorization", "Bearer " + mouadToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isForbidden());
    }
}
