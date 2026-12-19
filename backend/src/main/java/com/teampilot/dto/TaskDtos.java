package com.teampilot.dto;

import com.teampilot.model.TaskPriority;
import com.teampilot.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class TaskDtos {
    public record TaskRequest(
            @NotBlank @Size(max = 200) String title,
            @Size(max = 2000) String description,
            Long assigneeId,
            TaskPriority priority,
            LocalDate dueDate,
            TaskStatus status
    ) {}

    public record TaskStatusRequest(
            @NotNull TaskStatus status
    ) {}

    public record TaskResponse(
            Long id,
            String title,
            String description,
            Long projectId,
            Long assigneeId,
            String assigneeName,
            TaskPriority priority,
            LocalDate dueDate,
            TaskStatus status
    ) {}
}
