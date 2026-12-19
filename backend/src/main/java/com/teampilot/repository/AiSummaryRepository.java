package com.teampilot.repository;

import com.teampilot.model.AiSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiSummaryRepository extends JpaRepository<AiSummary, Long> {
    List<AiSummary> findByProjectIdOrderByGeneratedAtDesc(Long projectId);
}
