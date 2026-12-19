package com.teampilot.repository;

import com.teampilot.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN ProjectMember pm ON pm.project = p " +
           "WHERE p.manager.id = :userId OR pm.user.id = :userId")
    List<Project> findVisibleToUser(@Param("userId") Long userId);
}
