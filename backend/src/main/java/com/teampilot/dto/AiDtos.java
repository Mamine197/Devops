package com.teampilot.dto;

import java.time.Instant;
import java.util.List;

public class AiDtos {
    public record AiSummaryResponse(
            Long projectId,
            Instant generatedAt,
            List<String> highlights,
            String rawSummary,
            boolean degraded,
            String degradedMessage
    ) {}

    public record BlockerGroupDto(
            String theme,
            int count,
            List<String> sources
    ) {}

    public record BlockerAnalysisResponse(
            Long projectId,
            Instant generatedAt,
            List<BlockerGroupDto> groups,
            boolean degraded,
            String degradedMessage
    ) {}

    public record RecommendationDto(
            String id,
            String text,
            String source,
            String actionType
    ) {}

    public record RecommendationsResponse(
            Long projectId,
            Instant generatedAt,
            List<RecommendationDto> recommendations,
            boolean degraded,
            String degradedMessage
    ) {}
}
