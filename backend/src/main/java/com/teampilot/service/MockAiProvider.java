package com.teampilot.service;

import com.teampilot.dto.AiDtos.BlockerGroupDto;
import com.teampilot.dto.AiDtos.RecommendationDto;
import com.teampilot.model.Blocker;
import com.teampilot.model.DailyReport;
import com.teampilot.model.Task;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.*;

@Component("mockAiProvider")
public class MockAiProvider implements AiProvider {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM");

    @Override
    public List<String> summarizeReports(String projectName, List<DailyReport> reports) {
        if (reports.isEmpty()) {
            return List.of("Aucun compte rendu Daily Stand-up soumis récemment pour " + projectName + ".");
        }
        List<String> highlights = new ArrayList<>();
        long blockerCount = reports.stream().mapToLong(r -> r.getBlockers().size()).sum();

        for (DailyReport r : reports.stream().limit(4).toList()) {
            highlights.add(r.getAuthor().getName() + " (" + r.getReportDate().format(DATE_FMT) + ") : "
                    + r.getAccomplished() + " — Prévu : " + r.getPlanned());
        }
        highlights.add(blockerCount + " blocage(s) déclaré(s) sur la période analysée (" + reports.size() + " comptes rendus).");
        return highlights;
    }

    @Override
    public List<BlockerGroupDto> groupBlockers(String projectName, List<Blocker> blockers) {
        if (blockers.isEmpty()) {
            return List.of();
        }
        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (Blocker b : blockers) {
            String theme = classifyTheme(b.getDescription());
            String source = "Daily " + b.getReport().getReportDate().format(DATE_FMT)
                    + " (" + b.getReport().getAuthor().getName() + ") : " + b.getDescription();
            grouped.computeIfAbsent(theme, k -> new ArrayList<>()).add(source);
        }
        return grouped.entrySet().stream()
                .map(e -> new BlockerGroupDto(e.getKey(), e.getValue().size(), e.getValue()))
                .toList();
    }

    @Override
    public List<RecommendationDto> generateRecommendations(String projectName, List<Task> overdueTasks, List<Blocker> blockers) {
        List<RecommendationDto> recs = new ArrayList<>();
        if (!blockers.isEmpty()) {
            recs.add(new RecommendationDto(
                    "rec-blocker-1",
                    "Planifier un point de déblocage prioritaire pour traiter les " + blockers.size() + " blocage(s) ouvert(s).",
                    "Source : " + blockers.size() + " blocage(s) déclaré(s) dans les Daily Stand-up",
                    "REVIEW_BLOCKERS"
            ));
        }
        for (Task t : overdueTasks.stream().limit(3).toList()) {
            String assignee = t.getAssignee() != null ? t.getAssignee().getName() : "Non assigné";
            recs.add(new RecommendationDto(
                    "rec-task-" + t.getId(),
                    "Réévaluer l'échéance ou réaffecter la tâche « " + t.getTitle() + " » (responsable : " + assignee + ").",
                    "Source : tâche #" + t.getId() + ", échéance " + t.getDueDate(),
                    "REASSIGN_OR_EXTEND"
            ));
        }
        if (recs.isEmpty()) {
            recs.add(new RecommendationDto(
                    "rec-ok",
                    "L'avancement du projet " + projectName + " est nominal. Continuer le suivi quotidien.",
                    "Source : tableau de bord et Daily Stand-up",
                    "NONE"
            ));
        }
        return recs;
    }

    private String classifyTheme(String description) {
        String lower = description.toLowerCase(Locale.ROOT);
        if (lower.contains("vm") || lower.contains("staging") || lower.contains("k8s") || lower.contains("docker") || lower.contains("ci")) {
            return "Environnement & Infrastructure";
        }
        if (lower.contains("api") || lower.contains("quota") || lower.contains("ia") || lower.contains("clé")) {
            return "Intégration IA / API";
        }
        if (lower.contains("git") || lower.contains("merge") || lower.contains("conflit") || lower.contains("pr")) {
            return "Gestion de code & Git";
        }
        return "Autres blocages techniques";
    }
}
