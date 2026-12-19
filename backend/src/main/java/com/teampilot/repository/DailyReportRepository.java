package com.teampilot.repository;

import com.teampilot.model.DailyReport;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyReportRepository extends JpaRepository<DailyReport, Long> {
    @EntityGraph(attributePaths = {"author", "blockers"})
    List<DailyReport> findByProjectIdOrderByReportDateDesc(Long projectId);
    List<DailyReport> findByProjectIdAndReportDateOrderByIdDesc(Long projectId, LocalDate reportDate);
    List<DailyReport> findByAuthorIdOrderByReportDateDesc(Long authorId);
}
