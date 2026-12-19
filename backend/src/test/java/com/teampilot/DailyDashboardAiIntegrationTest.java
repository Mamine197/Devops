package com.teampilot;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teampilot.repository.AiSummaryRepository;
import com.teampilot.repository.BlockerRepository;
import com.teampilot.repository.DailyReportRepository;
import com.teampilot.repository.TaskRepository;
import com.teampilot.service.AiAssistantService;
import com.teampilot.service.AiProvider;
import com.teampilot.service.MockAiProvider;
import com.teampilot.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DailyDashboardAiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProjectService projectService;

    @Autowired
    private DailyReportRepository dailyReportRepository;

    @Autowired
    private BlockerRepository blockerRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private AiSummaryRepository aiSummaryRepository;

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
    void submitDailyReportAndConsultDashboardAndAi() throws Exception {
        String memberToken = login("jad@teampilot.ai", "Member123!");
        String pmToken = login("sarah@teampilot.ai", "Chef123!");

        // Member submits daily report on seeded project 1
        String dailyBody = """
                {
                  "accomplished": "Tests d'intégration terminés",
                  "planned": "Revue de code PR",
                  "blockers": [{"description": "Problème de connexion staging VM"}]
                }
                """;
        mockMvc.perform(post("/api/projects/1/daily-reports")
                        .header("Authorization", "Bearer " + memberToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dailyBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.blockers[0].description").value("Problème de connexion staging VM"));

        // PM consults dashboard
        mockMvc.perform(get("/api/projects/1/dashboard")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTasks").isNumber())
                .andExpect(jsonPath("$.openBlockers").isArray());

        // PM calls AI summary, blockers, recommendations
        mockMvc.perform(post("/api/projects/1/ai/summary")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.highlights").isArray())
                .andExpect(jsonPath("$.degraded").value(false));

        mockMvc.perform(post("/api/projects/1/ai/blockers")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groups").isArray());

        mockMvc.perform(post("/api/projects/1/ai/recommendations")
                        .header("Authorization", "Bearer " + pmToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recommendations").isArray());

        // Member cannot call PM-only AI endpoints
        mockMvc.perform(post("/api/projects/1/ai/summary")
                        .header("Authorization", "Bearer " + memberToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Transactional
    void aiServiceDegradesGracefullyWhenExternalProviderFails() {
        AiProvider failingExternal = mock(AiProvider.class);
        when(failingExternal.summarizeReports(anyString(), anyList()))
                .thenThrow(new RuntimeException("External API timeout"));

        AiAssistantService service = new AiAssistantService(
                projectService,
                dailyReportRepository,
                blockerRepository,
                taskRepository,
                aiSummaryRepository,
                new MockAiProvider(),
                failingExternal,
                "external"
        );

        var response = service.generateSummary(1L, "sarah@teampilot.ai");
        assertThat(response.degraded()).isTrue();
        assertThat(response.degradedMessage()).contains("indisponible");
        assertThat(response.highlights()).isNotEmpty();
    }
}
