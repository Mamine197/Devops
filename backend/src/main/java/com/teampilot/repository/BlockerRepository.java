package com.teampilot.repository;

import com.teampilot.model.Blocker;
import com.teampilot.model.BlockerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlockerRepository extends JpaRepository<Blocker, Long> {
    List<Blocker> findByReportProjectIdAndStatus(Long projectId, BlockerStatus status);
    List<Blocker> findByReportProjectId(Long projectId);
}
