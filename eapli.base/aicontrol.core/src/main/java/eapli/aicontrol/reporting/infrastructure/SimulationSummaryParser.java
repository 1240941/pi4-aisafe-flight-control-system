package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.reporting.domain.FlightExecutionStatus;
import eapli.aicontrol.reporting.domain.SafetyViolation;
import eapli.aicontrol.reporting.domain.SimulationReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SimulationSummaryParser {

    private static final Pattern FINAL_RESULT =
            Pattern.compile(
                    "FINAL VALIDATION RESULT:\\s*(PASS|FAIL)",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern TOTAL_FLIGHTS =
            Pattern.compile(
                    "Total flights:\\s*(\\d+)",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern FLIGHT_STATUS =
            Pattern.compile(
                    "Flight\\s+(\\d+)\\s*\\(plan id .*?, route (.*?)\\):\\s*(.*?)\\s*- records",
                    Pattern.CASE_INSENSITIVE);

    private static final Pattern EVENT_HEADER =
            Pattern.compile(
                    "Event\\s+(\\d+):\\s*(.*)");

    private static final Pattern SIM_TIME =
            Pattern.compile(
                    "Simulated time:\\s*([0-9.]+)\\s*s");

    private static final Pattern POSITION =
            Pattern.compile(
                    "lat=([-0-9.]+)\\s+lon=([-0-9.]+)");

    private SimulationSummaryParser() {
    }

    public static SimulationReport parse(final Path reportPath)
            throws IOException {

        final String content =
                Files.readString(reportPath, StandardCharsets.UTF_8);

        final boolean passed = extractValidationResult(content);

        final int totalFlights =
                extractTotalFlights(content);

        final List<FlightExecutionStatus> statuses =
                extractFlightStatuses(content);

        final List<SafetyViolation> violations =
                extractViolations(content);

        return new SimulationReport(
                passed,
                totalFlights,
                statuses,
                violations);
    }

    private static boolean extractValidationResult(
            final String content) {

        final Matcher matcher =
                FINAL_RESULT.matcher(content);

        boolean passed = false;

        while (matcher.find()) {
            passed =
                    "PASS".equalsIgnoreCase(
                            matcher.group(1));
        }

        return passed;
    }

    private static int extractTotalFlights(
            final String content) {

        final Matcher matcher =
                TOTAL_FLIGHTS.matcher(content);

        if (matcher.find()) {
            return Integer.parseInt(
                    matcher.group(1));
        }

        return 0;
    }

    private static List<FlightExecutionStatus> extractFlightStatuses(
            final String content) {

        final List<FlightExecutionStatus> result =
                new ArrayList<>();

        final Matcher matcher =
                FLIGHT_STATUS.matcher(content);

        while (matcher.find()) {

            final int flightNumber =
                    Integer.parseInt(
                            matcher.group(1));

            final String route =
                    matcher.group(2).trim();

            final String status =
                    matcher.group(3).trim();

            result.add(
                    new FlightExecutionStatus(
                            flightNumber,
                            route,
                            status));
        }

        return result;
    }

    private static List<SafetyViolation> extractViolations(
            final String content) {

        final List<SafetyViolation> result =
                new ArrayList<>();

        final String[] lines =
                content.split("\\R");

        int i = 0;

        while (i < lines.length) {

            final Matcher eventMatcher =
                    EVENT_HEADER.matcher(lines[i]);

            if (!eventMatcher.find()) {
                i++;
                continue;
            }

            final String type =
                    eventMatcher.group(2).trim();

            double time = 0.0;

            double latA = 0.0;
            double lonA = 0.0;

            double latB = 0.0;
            double lonB = 0.0;

            int positionsFound = 0;

            i++;

            while (i < lines.length
                    && !lines[i].startsWith("Event ")
                    && !lines[i].startsWith("---")) {

                final Matcher timeMatcher =
                        SIM_TIME.matcher(lines[i]);

                if (timeMatcher.find()) {
                    time =
                            Double.parseDouble(
                                    timeMatcher.group(1));
                }

                final Matcher posMatcher =
                        POSITION.matcher(lines[i]);

                if (posMatcher.find()) {

                    final double lat =
                            Double.parseDouble(
                                    posMatcher.group(1));

                    final double lon =
                            Double.parseDouble(
                                    posMatcher.group(2));

                    if (positionsFound == 0) {
                        latA = lat;
                        lonA = lon;
                    } else if (positionsFound == 1) {
                        latB = lat;
                        lonB = lon;
                    }

                    positionsFound++;
                }

                i++;
            }

            result.add(
                    new SafetyViolation(
                            type,
                            time,
                            latA,
                            lonA,
                            latB,
                            lonB));
        }

        return result;
    }
}