package eapli.aicontrol.flightplanvalidation.infrastructure;

import eapli.aicontrol.AppSettings;
import eapli.aicontrol.Application;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.ports.CPhysicsValidationAdapter;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationInput;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
            final ProcessBuilder builder = new ProcessBuilder(buildSimulatorCommand(executable, input));
            if (!runsViaWsl()) {
                builder.directory(input.workingDirectory().toFile());
            }
            // Simulator is verbose; drain to a log file so the child never blocks on a full pipe.
            final Path processLog = input.workingDirectory().resolve("simulator_process.log");
            builder.redirectOutput(processLog.toFile());
            builder.redirectError(ProcessBuilder.Redirect.appendTo(processLog.toFile()));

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

    private static List<String> buildSimulatorCommand(final String executable, final PhysicsValidationInput input) {
        final Path workDir = input.workingDirectory().toAbsolutePath().normalize();
        final Path json = input.flightPlanJson().toAbsolutePath().normalize();
        final String simulator = executable.trim();

        if (runsViaWsl()) {
            final String wslWorkDir = toWslPath(workDir);
            final String wslJson = toWslPath(json);
            final String wslSimulator = simulator.startsWith("/mnt/")
                    ? simulator
                    : toWslPath(Path.of(simulator));
            final String shellCommand = "cd " + shellQuote(wslWorkDir)
                    + " && " + shellQuote(wslSimulator) + " " + shellQuote(wslJson);
            return List.of("wsl", "bash", "-lc", shellCommand);
        }

        final List<String> command = new ArrayList<>();
        command.add(simulator);
        command.add(json.toString());
        return command;
    }

    private static boolean runsViaWsl() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static String toWslPath(final Path path) {
        final String normalized = path.toAbsolutePath().normalize().toString().replace('\\', '/');
        if (normalized.length() >= 2 && normalized.charAt(1) == ':') {
            return "/mnt/" + Character.toLowerCase(normalized.charAt(0)) + normalized.substring(2);
        }
        return normalized;
    }

    private static String shellQuote(final String value) {
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
