package com.teampilot.service;

import com.teampilot.dto.DailyDtos.BlockerRequest;
import com.teampilot.dto.DailyDtos.BlockerResponse;
import com.teampilot.dto.DailyDtos.DailyReportRequest;
import com.teampilot.dto.DailyDtos.DailyReportResponse;
import com.teampilot.exception.ResourceNotFoundException;
import com.teampilot.model.*;
import com.teampilot.repository.DailyReportRepository;
import com.teampilot.repository.TaskRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyReportService {

    private final DailyReportRepository dailyReportRepository;
    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final Counter dailySubmittedCounter;

    public DailyReportService(
            DailyReportRepository dailyReportRepository,
            TaskRepository taskRepository,
            ProjectService projectService,
            MeterRegistry meterRegistry) {
        this.dailyReportRepository = dailyReportRepository;
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.dailySubmittedCounter = meterRegistry.counter("teampilot.daily.reports.submitted");
    }

    @Transactional
    public DailyReportResponse submitReport(Long projectId, DailyReportRequest request, String userEmail) {
        Project project = projectService.getProjectAndVerifyAccess(projectId, userEmail);
        User author = projectService.getUserByEmail(userEmail);

        DailyReport report = new DailyReport();
        report.setProject(project);
        report.setAuthor(author);
        report.setReportDate(request.reportDate() != null ? request.reportDate() : LocalDate.now());
        report.setAccomplished(request.accomplished());
        report.setPlanned(request.planned());

        if (request.blockers() != null) {
            for (BlockerRequest br : request.blockers()) {
                Blocker blocker = new Blocker();
                blocker.setReport(report);
                blocker.setDescription(br.description());
                blocker.setStatus(BlockerStatus.OPEN);
                if (br.linkedTaskId() != null) {
                    Task linked = taskRepository.findById(br.linkedTaskId())
                            .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + br.linkedTaskId()));
                    blocker.setLinkedTask(linked);
                }
                report.getBlockers().add(blocker);
            }
        }

        DailyReport saved = dailyReportRepository.save(report);
        dailySubmittedCounter.increment();
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DailyReportResponse> listProjectReports(Long projectId, LocalDate date, String userEmail) {
        projectService.getProjectAndVerifyAccess(projectId, userEmail);
        List<DailyReport> reports = (date != null)
                ? dailyReportRepository.findByProjectIdAndReportDateOrderByIdDesc(projectId, date)
                : dailyReportRepository.findByProjectIdOrderByReportDateDesc(projectId);
        return reports.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<DailyReportResponse> listMyReports(String userEmail) {
        User user = projectService.getUserByEmail(userEmail);
        return dailyReportRepository.findByAuthorIdOrderByReportDateDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    private DailyReportResponse toResponse(DailyReport report) {
        List<BlockerResponse> blockers = report.getBlockers().stream()
                .map(b -> new BlockerResponse(
                        b.getId(),
                        b.getDescription(),
                        b.getLinkedTask() != null ? b.getLinkedTask().getId() : null,
                        b.getLinkedTask() != null ? b.getLinkedTask().getTitle() : null,
                        b.getStatus()))
                .toList();

        return new DailyReportResponse(
                report.getId(),
                report.getProject().getId(),
                report.getProject().getName(),
                report.getAuthor().getId(),
                report.getAuthor().getName(),
                report.getReportDate(),
                report.getAccomplished(),
                report.getPlanned(),
                blockers
        );
    }
}
