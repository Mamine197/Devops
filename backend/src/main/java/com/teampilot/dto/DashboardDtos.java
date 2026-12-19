package com.teampilot.dto;

import com.teampilot.model.TaskPriority;

import java.time.LocalDate;
import java.util.List;

public class DashboardDtos {
    public record OverdueTaskDto(
            Long id,
            String title,
            String assigneeName,
            LocalDate dueDate,
            TaskPriority priority
    ) {}

    public record BlockerSummaryDto(
            Long id,
            String description,
            String authorName,
            LocalDate reportDate
    ) {}

    public record DashboardResponse(
            Long projectId,
            String projectName,
            long todoCount,
            long inProgressCount,
            long doneCount,
            long overdueCount,
            long totalTasks,
            int progressPercent,
            List<OverdueTaskDto> overdueTasks,
            List<BlockerSummaryDto> openBlockers
    ) {}
}
