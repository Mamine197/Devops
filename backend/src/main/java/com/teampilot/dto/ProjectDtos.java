package com.teampilot.dto;

import com.teampilot.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class ProjectDtos {
    public record ProjectRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 2000) String description,
            LocalDate startDate,
            LocalDate dueDate,
            ProjectStatus status
    ) {}

    public record MemberDto(
            Long id,
            String name,
            String email,
            String role
    ) {}

    public record ProjectResponse(
            Long id,
            String name,
            String description,
            LocalDate startDate,
            LocalDate dueDate,
            ProjectStatus status,
            Long managerId,
            String managerName,
            int memberCount,
            int progressPercent,
            List<MemberDto> members
    ) {}
}
