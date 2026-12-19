package com.teampilot.controller;

import com.teampilot.dto.AiDtos.AiSummaryResponse;
import com.teampilot.dto.AiDtos.BlockerAnalysisResponse;
import com.teampilot.dto.AiDtos.RecommendationsResponse;
import com.teampilot.service.AiAssistantService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/projects/{projectId}/ai")
public class AiAssistantController {

    private final AiAssistantService aiAssistantService;

    public AiAssistantController(AiAssistantService aiAssistantService) {
        this.aiAssistantService = aiAssistantService;
    }

    @PostMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<AiSummaryResponse> generateSummary(@PathVariable Long projectId, Authentication auth) {
        return ResponseEntity.ok(aiAssistantService.generateSummary(projectId, auth.getName()));
    }

    @PostMapping("/blockers")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<BlockerAnalysisResponse> analyzeBlockers(@PathVariable Long projectId, Authentication auth) {
        return ResponseEntity.ok(aiAssistantService.analyzeBlockers(projectId, auth.getName()));
    }

    @PostMapping("/recommendations")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<RecommendationsResponse> getRecommendations(@PathVariable Long projectId, Authentication auth) {
        return ResponseEntity.ok(aiAssistantService.getRecommendations(projectId, auth.getName()));
    }
}
