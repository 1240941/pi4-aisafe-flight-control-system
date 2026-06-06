package eapli.aicontrol.flightplanvalidation.domain;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightPlanValidationReportTest {

    @Test
    void exposesReportFields() {
        final FlightPlan plan = new FlightPlan(
                "AI0801", "AI101", "CS-ALS01", LocalDateTime.now(), 1000,
                "pilot@alsafe.com", PlanStatus.VALIDATED, PlanTestStatus.TESTED);
        final Instant executedAt = Instant.parse("2026-06-01T12:00:00Z");
        final ValidationIssue issue = ValidationIssue.of("CODE", "message", "SCOPE");
        final FlightPlanValidationReport report = new FlightPlanValidationReport(
                false,
                "AI0801",
                executedAt,
                Optional.of("wx-1"),
                List.of(issue),
                Optional.of(plan));

        assertFalse(report.ok());
        assertEquals("AI0801", report.flightDesignator());
        assertEquals(executedAt, report.executedAt());
        assertEquals("wx-1", report.weatherSnapshotId().orElseThrow());
        assertEquals(1, report.issues().size());
        assertEquals(plan, report.updatedPlan().orElseThrow());
    }

    @Test
    void validationIssueExposesFields() {
        final ValidationIssue issue = ValidationIssue.of("DSL_SYNTACTIC", "bad token", "DSL_SYNTACTIC");
        assertEquals("DSL_SYNTACTIC", issue.code());
        assertEquals("bad token", issue.message());
        assertEquals("DSL_SYNTACTIC", issue.scope());
    }

    @Test
    void successReportCanHaveEmptyOptionalFields() {
        final FlightPlanValidationReport report = new FlightPlanValidationReport(
                true, "AI0801", Instant.now(), null, List.of(), null);
        assertTrue(report.ok());
        assertTrue(report.weatherSnapshotId().isEmpty());
        assertTrue(report.updatedPlan().isEmpty());
    }
}
