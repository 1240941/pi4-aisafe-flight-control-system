package eapli.aicontrol.reporting.infrastructure;

import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.infrastructure.SimulationReportParser;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;
import eapli.aicontrol.reporting.domain.SimulationViolationSummary;
import eapli.aicontrol.reporting.repositories.SimulationReportReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Objects;
import java.util.stream.Stream;

public class FileSystemSimulationReportReader implements SimulationReportReader {

    private static final String REPORT_FILENAME = "simulation_report.txt";

    private final Path reportsRoot;

    public FileSystemSimulationReportReader(final Path reportsRoot) {
        this.reportsRoot = Objects.requireNonNull(reportsRoot, "reportsRoot must not be null");
    }

    @Override
    public SimulationViolationSummary aggregateViolationsInPeriod(final String areaCode,
                                                                  final int year,
                                                                  final int month) {
        if (areaCode == null || areaCode.isBlank()) {
            throw new IllegalArgumentException("area code is required");
        }

        final Path areaDir = reportsRoot.resolve(areaCode.trim());
        if (!Files.isDirectory(areaDir)) {
            return SimulationViolationSummary.empty();
        }

        int simulations = 0;
        int failed = 0;
        int lossOfSeparation = 0;
        int predictedConflicts = 0;

        try (Stream<Path> walk = Files.walk(areaDir)) {
            for (final Path file : walk
                    .filter(Files::isRegularFile)
                    .filter(path -> REPORT_FILENAME.equals(path.getFileName().toString()))
                    .toList()) {
                if (!inPeriod(file, year, month)) {
                    continue;
                }
                simulations++;
                final PhysicsValidationResult result = parseQuietly(file);
                if (!result.ok()) {
                    failed++;
                }
                for (final ValidationIssue issue : result.issues()) {
                    if ("SAFETY_SEPARATION".equals(issue.code())) {
                        lossOfSeparation++;
                    }
                    if ("SAFETY_PREDICTED_CONFLICT".equals(issue.code())) {
                        predictedConflicts++;
                    }
                }
            }
        } catch (final IOException ex) {
            throw new IllegalStateException("Unable to scan simulation reports for area " + areaCode, ex);
        }

        return new SimulationViolationSummary(simulations, failed, lossOfSeparation, predictedConflicts);
    }

    private static PhysicsValidationResult parseQuietly(final Path file) {
        try {
            return SimulationReportParser.parse(file);
        } catch (final IOException ex) {
            return PhysicsValidationResult.failure(java.util.List.of(
                    ValidationIssue.of("PHYSICS_REPORT_READ_ERROR", ex.getMessage(), "PHYSICS_FEASIBILITY")));
        }
    }

    private static boolean inPeriod(final Path file, final int year, final int month) {
        try {
            final Instant modified = Files.getLastModifiedTime(file).toInstant();
            final YearMonth period = YearMonth.from(modified.atZone(ZoneId.systemDefault()));
            return period.getYear() == year && period.getMonthValue() == month;
        } catch (final IOException ex) {
            return false;
        }
    }
}
