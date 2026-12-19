package com.teampilot.service;

import com.teampilot.dto.AiDtos.BlockerGroupDto;
import com.teampilot.dto.AiDtos.RecommendationDto;
import com.teampilot.model.Blocker;
import com.teampilot.model.DailyReport;
import com.teampilot.model.Task;

import java.util.List;

public interface AiProvider {
    List<String> summarizeReports(String projectName, List<DailyReport> reports);
    List<BlockerGroupDto> groupBlockers(String projectName, List<Blocker> blockers);
    List<RecommendationDto> generateRecommendations(String projectName, List<Task> overdueTasks, List<Blocker> blockers);
}
