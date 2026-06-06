package eapli.aicontrol.flightplanvalidation.infrastructure;

import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses {@code simulation_report.txt} produced by the SCOMP simulator (US109).
 */
public final class SimulationReportParser {

    private static final Pattern FINAL_RESULT =
            Pattern.compile("FINAL VALIDATION RESULT:\\s*(PASS|FAIL)", Pattern.CASE_INSENSITIVE);

    private SimulationReportParser() {
    }

    public static PhysicsValidationResult parse(final Path reportPath) throws IOException {
        if (!Files.isRegularFile(reportPath)) {
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of("PHYSICS_REPORT_MISSING",
                            "Simulation report not found: " + reportPath,
                            "PHYSICS_FEASIBILITY")));
        }

        final String content = Files.readString(reportPath, StandardCharsets.UTF_8);
        final Matcher matcher = FINAL_RESULT.matcher(content);
        boolean pass = false;
        while (matcher.find()) {
            pass = "PASS".equalsIgnoreCase(matcher.group(1));
        }

        if (pass) {
            return PhysicsValidationResult.success();
        }

        final List<ValidationIssue> issues = new ArrayList<>();
        issues.add(ValidationIssue.of(
                "PHYSICS_FAIL",
                "C simulator reported FAIL (see simulation_report.txt for details).",
                "PHYSICS_FEASIBILITY"));

        if (content.contains("too-close-now:") || content.contains("Too-close-now")) {
            issues.add(ValidationIssue.of(
                    "SAFETY_SEPARATION",
                    "Safety separation violation detected during simulation.",
                    "PHYSICS_FEASIBILITY"));
        }
        if (content.contains("Predicted conflict")) {
            issues.add(ValidationIssue.of(
                    "SAFETY_PREDICTED_CONFLICT",
                    "Predicted conflict detected during simulation.",
                    "PHYSICS_FEASIBILITY"));
        }
        if (content.contains("INCOMPLETE")) {
            issues.add(ValidationIssue.of(
                    "PHYSICS_INCOMPLETE",
                    "Simulation stopped before completing the flight profile.",
                    "PHYSICS_FEASIBILITY"));
        }

        return PhysicsValidationResult.failure(issues);
    }
}
