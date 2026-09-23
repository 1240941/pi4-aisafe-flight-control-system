package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.reporting.domain.FlightExecutionStatus;
import eapli.aicontrol.reporting.domain.SafetyViolation;
import eapli.aicontrol.reporting.domain.SimulationReport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SimulationSummaryReportWriterTest {

    @Test
    void writesFullReportToFile(@TempDir Path dir) throws Exception {

        final Path output = dir.resolve("report.txt");

        final SimulationReport report =
                new SimulationReport(
                        true,
                        2,
                        List.of(
                                new FlightExecutionStatus(1, "LIS-PORTO", "OK"),
                                new FlightExecutionStatus(2, "MAD-LIS", "FAILED")
                        ),
                        List.of(
                                new SafetyViolation(
                                        "Loss of separation",
                                        120.5,
                                        41.1,
                                        -8.6,
                                        41.2,
                                        -8.7
                                )
                        )
                );

        SimulationSummaryReportWriter.write(report, output);

        assertTrue(Files.exists(output));

        final String content = Files.readString(output);

        assertTrue(content.contains("SIMULATION SUMMARY REPORT"));
        assertTrue(content.contains("Validation Result: PASS"));
        assertTrue(content.contains("Total flights: 2"));
        assertTrue(content.contains("Flight 1 (LIS-PORTO): OK"));
        assertTrue(content.contains("Violation #1"));
        assertTrue(content.contains("Loss of separation"));
        assertTrue(content.contains("OVERALL RESULT: PASS"));
    }

    @Test
    void writesNoViolationsMessage(@TempDir Path dir) throws Exception {

        final Path output = dir.resolve("report.txt");

        final SimulationReport report =
                new SimulationReport(
                        false,
                        0,
                        List.of(),
                        List.of()
                );

        SimulationSummaryReportWriter.write(report, output);

        final String content = Files.readString(output);

        assertTrue(content.contains("No safety violations detected."));
        assertTrue(content.contains("OVERALL RESULT: FAIL"));
    }

    @Test
    void createsParentDirectoriesAutomatically(@TempDir Path dir) throws Exception {

        final Path nested = dir.resolve("nested/dir/report.txt");

        final SimulationReport report =
                new SimulationReport(
                        true,
                        0,
                        List.of(),
                        List.of()
                );

        SimulationSummaryReportWriter.write(report, nested);

        assertTrue(Files.exists(nested));
    }
}