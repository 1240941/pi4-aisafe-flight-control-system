package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.reporting.domain.SimulationViolationSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileSystemSimulationReportReaderTest {

    @Test
    void returnsEmptySummaryWhenAreaDirectoryMissing(@TempDir final Path root) {
        final FileSystemSimulationReportReader reader = new FileSystemSimulationReportReader(root);
        assertEquals(SimulationViolationSummary.empty(),
                reader.aggregateViolationsInPeriod("PT_NORTH", 2026, 6));
    }

    @Test
    void aggregatesPassAndFailReportsInPeriod(@TempDir final Path root) throws Exception {
        final Path areaDir = root.resolve("PT_NORTH");
        Files.createDirectories(areaDir);

        final Path passReport = areaDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_pass.txt", passReport);
        touch(passReport, YearMonth.of(2026, 6));

        final Path failDir = areaDir.resolve("failed");
        Files.createDirectories(failDir);
        final Path failReport = failDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_fail.txt", failReport);
        touch(failReport, YearMonth.of(2026, 6));

        final SimulationViolationSummary summary =
                new FileSystemSimulationReportReader(root).aggregateViolationsInPeriod("PT_NORTH", 2026, 6);

        assertEquals(2, summary.simulationsInPeriod());
        assertEquals(1, summary.simulationsFailed());
        assertEquals(1, summary.lossOfSeparationEvents());
    }

    @Test
    void ignoresReportsOutsidePeriod(@TempDir final Path root) throws Exception {
        final Path areaDir = root.resolve("PT_NORTH");
        Files.createDirectories(areaDir);
        final Path report = areaDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_pass.txt", report);
        touch(report, YearMonth.of(2026, 7));

        final SimulationViolationSummary summary =
                new FileSystemSimulationReportReader(root).aggregateViolationsInPeriod("PT_NORTH", 2026, 6);

        assertEquals(0, summary.simulationsInPeriod());
    }

    @Test
    void rejectsBlankAreaCode(@TempDir final Path root) {
        assertThrows(IllegalArgumentException.class,
                () -> new FileSystemSimulationReportReader(root).aggregateViolationsInPeriod(" ", 2026, 6));
    }

    @Test
    void constructorRejectsNullRoot() {
        assertThrows(NullPointerException.class, () -> new FileSystemSimulationReportReader(null));
    }

    @Test
    void trimsAreaCodeWhenScanning(@TempDir final Path root) throws Exception {
        final Path areaDir = root.resolve("PT_NORTH");
        Files.createDirectories(areaDir);
        final Path report = areaDir.resolve("simulation_report.txt");
        copyResource("flightplanvalidation/simulation_report_pass.txt", report);
        touch(report, YearMonth.of(2026, 6));

        assertEquals(1, new FileSystemSimulationReportReader(root)
                .aggregateViolationsInPeriod(" PT_NORTH ", 2026, 6).simulationsInPeriod());
    }

    @Test
    void countsPredictedConflictIssues(@TempDir final Path root) throws Exception {
        final Path areaDir = root.resolve("PT_NORTH");
        Files.createDirectories(areaDir);
        final Path report = areaDir.resolve("simulation_report.txt");
        Files.writeString(report, """
                FINAL VALIDATION RESULT: FAIL
                Predicted conflict at waypoint
                """);
        touch(report, YearMonth.of(2026, 6));

        final SimulationViolationSummary summary =
                new FileSystemSimulationReportReader(root).aggregateViolationsInPeriod("PT_NORTH", 2026, 6);

        assertEquals(1, summary.predictedConflictEvents());
    }

    private static void touch(final Path file, final YearMonth period) throws Exception {
        final Instant instant = period.atDay(10).atStartOfDay(ZoneId.systemDefault()).toInstant();
        Files.setLastModifiedTime(file, FileTime.from(instant));
    }

    private static void copyResource(final String resource, final Path target) throws Exception {
        try (InputStream in = FileSystemSimulationReportReaderTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(in, "missing test resource: " + resource);
            Files.copy(in, target);
        }
    }
}
