package com.teampilot.dto;

import com.teampilot.model.BlockerStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class DailyDtos {
    public record BlockerRequest(
            @NotBlank @Size(max = 1000) String description,
            Long linkedTaskId
    ) {}

    public record BlockerResponse(
            Long id,
            String description,
            Long linkedTaskId,
            String linkedTaskTitle,
            BlockerStatus status
    ) {}

    public record DailyReportRequest(
            LocalDate reportDate,
            @NotBlank @Size(max = 2000) String accomplished,
            @NotBlank @Size(max = 2000) String planned,
            @Valid List<BlockerRequest> blockers
    ) {}

    public record DailyReportResponse(
            Long id,
            Long projectId,
            String projectName,
            Long authorId,
            String authorName,
            LocalDate reportDate,
            String accomplished,
            String planned,
            List<BlockerResponse> blockers
    ) {}
}
