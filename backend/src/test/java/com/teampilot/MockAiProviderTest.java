package com.teampilot;

import com.teampilot.model.Blocker;
import com.teampilot.model.DailyReport;
import com.teampilot.model.Task;
import com.teampilot.model.User;
import com.teampilot.service.MockAiProvider;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MockAiProviderTest {

    private final MockAiProvider provider = new MockAiProvider();

    @Test
    void summarizeReportsHandlesEmptyAndNonEmpty() {
        assertThat(provider.summarizeReports("Demo", List.of())).hasSize(1);

        User author = new User();
        author.setName("Jad");
        DailyReport report = new DailyReport();
        report.setAuthor(author);
        report.setReportDate(LocalDate.of(2026, 12, 19));
        report.setAccomplished("API JWT");
        report.setPlanned("Tests");

        List<String> summary = provider.summarizeReports("Demo", List.of(report));
        assertThat(summary).hasSize(2);
        assertThat(summary.get(0)).contains("Jad");
    }

    @Test
    void groupBlockersCategorizesByTheme() {
        User author = new User();
        author.setName("Zakaria");
        DailyReport report = new DailyReport();
        report.setAuthor(author);
        report.setReportDate(LocalDate.of(2026, 12, 19));

        Blocker b1 = new Blocker();
        b1.setReport(report);
        b1.setDescription("VM staging indisponible");

        Blocker b2 = new Blocker();
        b2.setReport(report);
        b2.setDescription("Quota API IA dépassé");

        var groups = provider.groupBlockers("Demo", List.of(b1, b2));
        assertThat(groups).hasSize(2);
    }

    @Test
    void generateRecommendationsIncludesOverdueTasks() {
        Task overdue = new Task();
        overdue.setId(42L);
        overdue.setTitle("Configurer Sonar");
        overdue.setDueDate(LocalDate.of(2026, 12, 10));

        var recs = provider.generateRecommendations("Demo", List.of(overdue), List.of());
        assertThat(recs).hasSize(1);
        assertThat(recs.get(0).text()).contains("Configurer Sonar");
    }
}
