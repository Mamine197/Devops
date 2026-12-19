package com.teampilot.service;

import com.teampilot.dto.AiDtos.*;
import com.teampilot.model.*;
import com.teampilot.repository.AiSummaryRepository;
import com.teampilot.repository.BlockerRepository;
import com.teampilot.repository.DailyReportRepository;
import com.teampilot.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class AiAssistantService {

    private static final Logger log = LoggerFactory.getLogger(AiAssistantService.class);
    private static final String DEGRADED_MSG = "Le service d'IA externe est indisponible. Mode de repli activé ; l'application reste pleinement utilisable.";

    private final ProjectService projectService;
    private final DailyReportRepository dailyReportRepository;
    private final BlockerRepository blockerRepository;
    private final TaskRepository taskRepository;
    private final AiSummaryRepository aiSummaryRepository;
    private final AiProvider mockAiProvider;
    private final AiProvider externalAiProvider;
    private final String providerMode;

    public AiAssistantService(
            ProjectService projectService,
            DailyReportRepository dailyReportRepository,
            BlockerRepository blockerRepository,
            TaskRepository taskRepository,
            AiSummaryRepository aiSummaryRepository,
            @Qualifier("mockAiProvider") AiProvider mockAiProvider,
            @Qualifier("externalAiProvider") AiProvider externalAiProvider,
            @Value("${app.ai.provider:mock}") String providerMode) {
        this.projectService = projectService;
        this.dailyReportRepository = dailyReportRepository;
        this.blockerRepository = blockerRepository;
        this.taskRepository = taskRepository;
        this.aiSummaryRepository = aiSummaryRepository;
        this.mockAiProvider = mockAiProvider;
        this.externalAiProvider = externalAiProvider;
        this.providerMode = providerMode;
    }

    @Transactional
    public AiSummaryResponse generateSummary(Long projectId, String userEmail) {
        Project project = projectService.getProjectAndVerifyAccess(projectId, userEmail);
        List<DailyReport> reports = dailyReportRepository.findByProjectIdOrderByReportDateDesc(projectId);

        boolean degraded = false;
        String degradedMsg = null;
        List<String> highlights;
        try {
            highlights = activeProvider().summarizeReports(project.getName(), reports);
        } catch (Exception ex) {
            log.warn("AI provider failed during summary generation, falling back to MockAiProvider: {}", ex.getMessage());
            degraded = true;
            degradedMsg = DEGRADED_MSG;
            highlights = mockAiProvider.summarizeReports(project.getName(), reports);
        }

        String raw = String.join("\n", highlights);
        AiSummary entity = new AiSummary();
        entity.setProject(project);
        entity.setContent(raw);
        entity.setType(AiSummaryType.SUMMARY);
        aiSummaryRepository.save(entity);

        return new AiSummaryResponse(projectId, Instant.now(), highlights, raw, degraded, degradedMsg);
    }

    @Transactional
    public BlockerAnalysisResponse analyzeBlockers(Long projectId, String userEmail) {
        Project project = projectService.getProjectAndVerifyAccess(projectId, userEmail);
        List<Blocker> blockers = blockerRepository.findByReportProjectIdAndStatus(projectId, BlockerStatus.OPEN);

        boolean degraded = false;
        String degradedMsg = null;
        List<BlockerGroupDto> groups;
        try {
            groups = activeProvider().groupBlockers(project.getName(), blockers);
        } catch (Exception ex) {
            log.warn("AI provider failed during blocker analysis, falling back to MockAiProvider: {}", ex.getMessage());
            degraded = true;
            degradedMsg = DEGRADED_MSG;
            groups = mockAiProvider.groupBlockers(project.getName(), blockers);
        }

        return new BlockerAnalysisResponse(projectId, Instant.now(), groups, degraded, degradedMsg);
    }

    @Transactional(readOnly = true)
    public RecommendationsResponse getRecommendations(Long projectId, String userEmail) {
        Project project = projectService.getProjectAndVerifyAccess(projectId, userEmail);
        List<Task> overdueTasks = taskRepository.findByProjectIdAndDueDateBeforeAndStatusNot(
                projectId, LocalDate.now(), TaskStatus.DONE);
        List<Blocker> blockers = blockerRepository.findByReportProjectIdAndStatus(projectId, BlockerStatus.OPEN);

        boolean degraded = false;
        String degradedMsg = null;
        List<RecommendationDto> recommendations;
        try {
            recommendations = activeProvider().generateRecommendations(project.getName(), overdueTasks, blockers);
        } catch (Exception ex) {
            log.warn("AI provider failed during recommendations, falling back to MockAiProvider: {}", ex.getMessage());
            degraded = true;
            degradedMsg = DEGRADED_MSG;
            recommendations = mockAiProvider.generateRecommendations(project.getName(), overdueTasks, blockers);
        }

        return new RecommendationsResponse(projectId, Instant.now(), recommendations, degraded, degradedMsg);
    }

    private AiProvider activeProvider() {
        return "mock".equalsIgnoreCase(providerMode) ? mockAiProvider : externalAiProvider;
    }
}
