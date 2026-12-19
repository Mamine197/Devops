package com.teampilot.service;

import com.teampilot.dto.DashboardDtos.BlockerSummaryDto;
import com.teampilot.dto.DashboardDtos.DashboardResponse;
import com.teampilot.dto.DashboardDtos.OverdueTaskDto;
import com.teampilot.model.BlockerStatus;
import com.teampilot.model.Project;
import com.teampilot.model.TaskStatus;
import com.teampilot.repository.BlockerRepository;
import com.teampilot.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final ProjectService projectService;
    private final TaskRepository taskRepository;
    private final BlockerRepository blockerRepository;

    public DashboardService(
            ProjectService projectService,
            TaskRepository taskRepository,
            BlockerRepository blockerRepository) {
        this.projectService = projectService;
        this.taskRepository = taskRepository;
        this.blockerRepository = blockerRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long projectId, String userEmail) {
        Project project = projectService.getProjectAndVerifyAccess(projectId, userEmail);

        long todo = taskRepository.countByProjectIdAndStatus(projectId, TaskStatus.TODO);
        long inProgress = taskRepository.countByProjectIdAndStatus(projectId, TaskStatus.IN_PROGRESS);
        long done = taskRepository.countByProjectIdAndStatus(projectId, TaskStatus.DONE);
        long total = todo + inProgress + done;
        int progress = total == 0 ? 0 : (int) Math.round((done * 100.0) / total);

        List<OverdueTaskDto> overdueTasks = taskRepository
                .findByProjectIdAndDueDateBeforeAndStatusNot(projectId, LocalDate.now(), TaskStatus.DONE)
                .stream()
                .map(t -> new OverdueTaskDto(
                        t.getId(),
                        t.getTitle(),
                        t.getAssignee() != null ? t.getAssignee().getName() : "Non assigné",
                        t.getDueDate(),
                        t.getPriority()))
                .toList();

        List<BlockerSummaryDto> openBlockers = blockerRepository
                .findByReportProjectIdAndStatus(projectId, BlockerStatus.OPEN)
                .stream()
                .map(b -> new BlockerSummaryDto(
                        b.getId(),
                        b.getDescription(),
                        b.getReport().getAuthor().getName(),
                        b.getReport().getReportDate()))
                .toList();

        return new DashboardResponse(
                project.getId(),
                project.getName(),
                todo,
                inProgress,
                done,
                overdueTasks.size(),
                total,
                progress,
                overdueTasks,
                openBlockers
        );
    }
}
