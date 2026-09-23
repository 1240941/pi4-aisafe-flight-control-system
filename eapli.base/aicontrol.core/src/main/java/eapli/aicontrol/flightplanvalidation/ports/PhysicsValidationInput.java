package eapli.aicontrol.flightplanvalidation.ports;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Input contract for the C physics simulator adapter (ProcessBuilder integration).
 */
public final class PhysicsValidationInput {

    private final Path workingDirectory;
    private final Path flightPlanJson;

    public PhysicsValidationInput(final Path workingDirectory, final Path flightPlanJson) {
        this.workingDirectory = Objects.requireNonNull(workingDirectory, "workingDirectory must not be null");
        this.flightPlanJson = Objects.requireNonNull(flightPlanJson, "flightPlanJson must not be null");
    }

    public Path workingDirectory() {
        return workingDirectory;
    }

    public Path flightPlanJson() {
        return flightPlanJson;
    }
}
