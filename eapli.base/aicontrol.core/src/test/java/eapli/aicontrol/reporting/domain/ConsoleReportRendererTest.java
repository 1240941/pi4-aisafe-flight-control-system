package eapli.aicontrol.reporting.domain;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsoleReportRendererTest {

    private final ConsoleReportRenderer renderer = new ConsoleReportRenderer();

    @Test
    void renderIncludesStatisticsAndViolations() {
        final Report report = new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.parse("2026-06-15T10:00:00Z"),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                null,
                Map.of(PlanStatus.DRAFT, 2, PlanStatus.VALIDATED, 1),
                3,
                Map.of(PilotStatus.ACTIVE, 5, PilotStatus.INACTIVE, 1),
                4,
                new SimulationViolationSummary(2, 1, 1, 0));

        final String output = renderer.render(report);

        assertTrue(output.contains("MONTHLY_STATISTICS"));
        assertTrue(output.contains("PT_NORTH"));
        assertTrue(output.contains("2026-06"));
        assertTrue(output.contains("fco@aicontrol.local"));
        assertTrue(output.contains("DRAFT"));
        assertTrue(output.contains("Simulation violations"));
        assertTrue(output.contains("Loss of separation events"));
    }

    @Test
    void renderIncludesOptionalFlightDesignator() {
        final Report report = new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.parse("2026-06-15T10:00:00Z"),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                new FlightDesignator("AL1121"),
                Map.of(),
                0,
                Map.of(),
                0,
                SimulationViolationSummary.empty());

        assertTrue(renderer.render(report).contains("AL1121"));
    }

    @Test
    void renderRejectsNullReport() {
        assertThrows(IllegalArgumentException.class, () -> renderer.render(null));
    }
}
