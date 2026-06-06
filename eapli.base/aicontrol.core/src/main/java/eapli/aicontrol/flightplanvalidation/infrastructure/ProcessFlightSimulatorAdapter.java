package eapli.aicontrol.flightplanvalidation.infrastructure;

import eapli.aicontrol.AppSettings;
import eapli.aicontrol.Application;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.ports.CPhysicsValidationAdapter;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationInput;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Runs the SCOMP {@code simulator} executable via {@link ProcessBuilder}.
 */
public final class ProcessFlightSimulatorAdapter implements CPhysicsValidationAdapter {

    private static final String REPORT_FILENAME = "simulation_report.txt";

    private final AppSettings settings;

    public ProcessFlightSimulatorAdapter() {
        this(Application.settings());
    }

    ProcessFlightSimulatorAdapter(final AppSettings settings) {
        this.settings = settings;
    }

    @Override
    public PhysicsValidationResult testFlight(final PhysicsValidationInput input) {
        if (!settings.isSimulatorEnabled()) {
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of(
                            "SIMULATOR_DISABLED",
                            "Flight simulator is disabled (set simulator.enabled=true in application.properties).",
                            "PHYSICS_FEASIBILITY")));
        }

        final String executable = settings.getSimulatorExecutable();
        if (executable == null || executable.isBlank()) {
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of(
                            "SIMULATOR_EXECUTABLE_MISSING",
                            "Flight simulator executable path is not configured (simulator.executable).",
                            "PHYSICS_FEASIBILITY")));
        }

        try {
            final ProcessBuilder builder = new ProcessBuilder(
                    executable.trim(),
                    input.flightPlanJson().toAbsolutePath().toString());
            builder.directory(input.workingDirectory().toFile());
            builder.redirectErrorStream(true);

            final Process process = builder.start();
            final int timeoutSeconds = settings.getSimulatorTimeoutSeconds();
            final boolean finished = process.waitFor(timeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                return PhysicsValidationResult.failure(List.of(
                        ValidationIssue.of(
                                "SIMULATOR_TIMEOUT",
                                "Flight simulator exceeded timeout of " + timeoutSeconds + " seconds.",
                                "PHYSICS_FEASIBILITY")));
            }

            if (process.exitValue() != 0) {
                return PhysicsValidationResult.failure(List.of(
                        ValidationIssue.of(
                                "SIMULATOR_EXIT_ERROR",
                                "Flight simulator exited with code " + process.exitValue() + ".",
                                "PHYSICS_FEASIBILITY")));
            }

            final Path reportPath = input.workingDirectory().resolve(REPORT_FILENAME);
            return SimulationReportParser.parse(reportPath);
        } catch (final IOException ex) {
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of(
                            "SIMULATOR_IO_ERROR",
                            "Failed to run flight simulator: " + ex.getMessage(),
                            "PHYSICS_FEASIBILITY")));
        } catch (final InterruptedException ex) {
            Thread.currentThread().interrupt();
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of(
                            "SIMULATOR_INTERRUPTED",
                            "Flight simulator execution was interrupted.",
                            "PHYSICS_FEASIBILITY")));
        }
    }
}
