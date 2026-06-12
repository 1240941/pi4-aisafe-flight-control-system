package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.reporting.domain.FlightExecutionStatus;
import eapli.aicontrol.reporting.domain.SafetyViolation;
import eapli.aicontrol.reporting.domain.SimulationReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * US111 - Generates human-readable simulation report for Flight Control Operator.
 */
public final class SimulationSummaryReportWriter {

    private SimulationSummaryReportWriter() {
    }

    public static void write(
            final SimulationReport report,
            final Path outputPath) throws IOException {

        Files.createDirectories(outputPath.getParent());

        final StringBuilder sb = new StringBuilder();

        sb.append("=================================================\n");
        sb.append("        SIMULATION SUMMARY REPORT (US111)\n");
        sb.append("=================================================\n\n");

        // Validation result
        sb.append("Validation Result: ")
                .append(report.passed() ? "PASS" : "FAIL")
                .append("\n\n");

        // Flights summary
        sb.append("--- Flights Summary ---\n");
        sb.append("Total flights: ")
                .append(report.totalFlights())
                .append("\n\n");

        sb.append("--- Flight Execution Status ---\n");

        for (final FlightExecutionStatus fs : report.flightStatuses()) {
            sb.append("Flight ")
                    .append(fs.flightNumber())
                    .append(" (")
                    .append(fs.route())
                    .append("): ")
                    .append(fs.status())
                    .append("\n");
        }

        sb.append("\n");

        // Safety violations
        sb.append("--- Safety Violations ---\n");

        if (report.violations().isEmpty()) {
            sb.append("No safety violations detected.\n");
        } else {
            int i = 1;
            for (final SafetyViolation v : report.violations()) {
                sb.append("Violation #").append(i++).append("\n");
                sb.append("Type: ").append(v.type()).append("\n");
                sb.append("Time: ").append(v.simulatedTimeSeconds()).append(" s\n\n");

                sb.append("Flight A Position:\n");
                sb.append("Lat: ").append(v.latitudeA())
                        .append(" Lon: ").append(v.longitudeA()).append("\n\n");

                sb.append("Flight B Position:\n");
                sb.append("Lat: ").append(v.latitudeB())
                        .append(" Lon: ").append(v.longitudeB()).append("\n\n");

                sb.append("-----------------------------------\n");
            }
        }

        // Final result
        sb.append("\n=================================================\n");
        sb.append("OVERALL RESULT: ")
                .append(report.passed() ? "PASS" : "FAIL")
                .append("\n");
        sb.append("=================================================\n");

        Files.writeString(outputPath, sb.toString(), StandardCharsets.UTF_8);
    }
}