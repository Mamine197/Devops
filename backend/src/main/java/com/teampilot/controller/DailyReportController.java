package com.teampilot.controller;

import com.teampilot.dto.DailyDtos.DailyReportRequest;
import com.teampilot.dto.DailyDtos.DailyReportResponse;
import com.teampilot.service.DailyReportService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DailyReportController {

    private final DailyReportService dailyReportService;

    public DailyReportController(DailyReportService dailyReportService) {
        this.dailyReportService = dailyReportService;
    }

    @PostMapping("/projects/{projectId}/daily-reports")
    public ResponseEntity<DailyReportResponse> submitReport(
            @PathVariable Long projectId,
            @Valid @RequestBody DailyReportRequest request,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dailyReportService.submitReport(projectId, request, auth.getName()));
    }

    @GetMapping("/projects/{projectId}/daily-reports")
    public ResponseEntity<List<DailyReportResponse>> listProjectReports(
            @PathVariable Long projectId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Authentication auth) {
        return ResponseEntity.ok(dailyReportService.listProjectReports(projectId, date, auth.getName()));
    }

    @GetMapping("/daily-reports/me")
    public ResponseEntity<List<DailyReportResponse>> listMyReports(Authentication auth) {
        return ResponseEntity.ok(dailyReportService.listMyReports(auth.getName()));
    }
}
