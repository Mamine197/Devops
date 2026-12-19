package com.teampilot.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_reports")
public class DailyReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(nullable = false)
    private LocalDate reportDate;

    @Column(nullable = false, length = 2000)
    private String accomplished;

    @Column(nullable = false, length = 2000)
    private String planned;

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Blocker> blockers = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }

    public String getAccomplished() { return accomplished; }
    public void setAccomplished(String accomplished) { this.accomplished = accomplished; }

    public String getPlanned() { return planned; }
    public void setPlanned(String planned) { this.planned = planned; }

    public List<Blocker> getBlockers() { return blockers; }
    public void setBlockers(List<Blocker> blockers) { this.blockers = blockers; }
}
