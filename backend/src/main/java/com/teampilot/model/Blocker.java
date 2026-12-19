package com.teampilot.model;

import jakarta.persistence.*;

@Entity
@Table(name = "blockers")
public class Blocker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private DailyReport report;

    @Column(nullable = false, length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_task_id")
    private Task linkedTask;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BlockerStatus status = BlockerStatus.OPEN;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public DailyReport getReport() { return report; }
    public void setReport(DailyReport report) { this.report = report; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Task getLinkedTask() { return linkedTask; }
    public void setLinkedTask(Task linkedTask) { this.linkedTask = linkedTask; }

    public BlockerStatus getStatus() { return status; }
    public void setStatus(BlockerStatus status) { this.status = status; }
}
