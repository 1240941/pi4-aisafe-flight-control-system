package eapli.aicontrol.reporting.domain;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportTest {

    @Test
    void buildsReportWithDefaultedStatusMaps() {
        final Map<PlanStatus, Integer> plans = new EnumMap<>(PlanStatus.class);
        plans.put(PlanStatus.DRAFT, 2);
        final Map<PilotStatus, Integer> pilots = new EnumMap<>(PilotStatus.class);
        pilots.put(PilotStatus.ACTIVE, 4);

        final Report report = new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.parse("2026-06-15T10:00:00Z"),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                new FlightDesignator("AI1121"),
                plans,
                2,
                pilots,
                3,
                SimulationViolationSummary.empty());

        assertEquals(ReportType.MONTHLY_STATISTICS, report.type());
        assertEquals("2026-06", report.period().label());
        assertEquals("PT_NORTH", report.areaCode().code());
        assertEquals("fco@aicontrol.local", report.generatedBy().address());
        assertEquals("AI1121", report.analyzes().designator());
        assertEquals(2, report.registeredPlansByStatus().get(PlanStatus.DRAFT));
        assertEquals(0, report.registeredPlansByStatus().get(PlanStatus.VALIDATED));
        assertEquals(2, report.departuresInPeriod());
        assertEquals(4, report.pilotsByRosterStatus().get(PilotStatus.ACTIVE));
        assertEquals(3, report.activeRoutes());
    }

    @Test
    void allowsOptionalFlightDesignator() {
        final Report report = sampleReport(null);
        assertNull(report.analyzes());
    }

    @Test
    void rejectsNullMandatoryFields() {
        assertThrows(NullPointerException.class, () -> new Report(
                null,
                new ReportPeriod(2026, 6),
                Instant.now(),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                null,
                Map.of(),
                0,
                Map.of(),
                0,
                SimulationViolationSummary.empty()));
        assertThrows(NullPointerException.class, () -> new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.now(),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                null,
                Map.of(),
                0,
                Map.of(),
                0,
                null));
    }

    private static Report sampleReport(final FlightDesignator designator) {
        return new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.now(),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                designator,
                Map.of(),
                0,
                Map.of(),
                0,
                SimulationViolationSummary.empty());
    }
}
