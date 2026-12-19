package com.teampilot.service;

import com.teampilot.dto.AiDtos.BlockerGroupDto;
import com.teampilot.dto.AiDtos.RecommendationDto;
import com.teampilot.model.Blocker;
import com.teampilot.model.DailyReport;
import com.teampilot.model.Task;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component("externalAiProvider")
public class ExternalAiProvider implements AiProvider {

    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final RestTemplate restTemplate = new RestTemplate();

    public ExternalAiProvider(
            @Value("${app.ai.api-key:}") String apiKey,
            @Value("${app.ai.api-url}") String apiUrl,
            @Value("${app.ai.model}") String model) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.model = model;
    }

    @Override
    public List<String> summarizeReports(String projectName, List<DailyReport> reports) {
        String prompt = "Résume en français en 3 à 4 puces concises les Daily Stand-up du projet " + projectName + ":\n"
                + reports.stream()
                .map(r -> "- " + r.getAuthor().getName() + " (" + r.getReportDate() + "): réalisé=" + r.getAccomplished() + ", prévu=" + r.getPlanned())
                .reduce("", (a, b) -> a + "\n" + b);
        String reply = callLlm(prompt);
        return List.of(reply.split("\n"));
    }

    @Override
    public List<BlockerGroupDto> groupBlockers(String projectName, List<Blocker> blockers) {
        if (blockers.isEmpty()) return List.of();
        String prompt = "Regroupe ces blocages par thème pour le projet " + projectName + ":\n"
                + blockers.stream().map(b -> "- " + b.getDescription()).reduce("", (a, b) -> a + "\n" + b);
        String reply = callLlm(prompt);
        return List.of(new BlockerGroupDto("Synthèse IA", blockers.size(), List.of(reply)));
    }

    @Override
    public List<RecommendationDto> generateRecommendations(String projectName, List<Task> overdueTasks, List<Blocker> blockers) {
        String prompt = "Propose des recommandations de suivi vérifiables pour " + projectName
                + " (" + overdueTasks.size() + " tâches en retard, " + blockers.size() + " blocages).";
        String reply = callLlm(prompt);
        return List.of(new RecommendationDto("ext-1", reply, "Analyse LLM externe", "REVIEW"));
    }

    @SuppressWarnings("unchecked")
    private String callLlm(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Clé API IA manquante");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", prompt))
        );
        Map<String, Object> response = restTemplate.postForObject(apiUrl, new HttpEntity<>(body, headers), Map.class);
        if (response == null || !response.containsKey("choices")) {
            throw new IllegalStateException("Réponse invalide du service IA");
        }
        List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
        if (choices.isEmpty()) {
            throw new IllegalStateException("Aucun choix retourné par le service IA");
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        return String.valueOf(message.get("content"));
    }
}
