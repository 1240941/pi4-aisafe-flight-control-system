package eapli.aicontrol.reporting.domain;

import java.util.List;

public final class SimulationReport {

    private final boolean passed;
    private final int totalFlights;

    private final List<FlightExecutionStatus> flightStatuses;
    private final List<SafetyViolation> violations;

    public SimulationReport(
            final boolean passed,
            final int totalFlights,
            final List<FlightExecutionStatus> flightStatuses,
            final List<SafetyViolation> violations) {

        this.passed = passed;
        this.totalFlights = totalFlights;
        this.flightStatuses = List.copyOf(flightStatuses);
        this.violations = List.copyOf(violations);
    }

    public boolean passed() {
        return passed;
    }

    public int totalFlights() {
        return totalFlights;
    }

    public List<FlightExecutionStatus> flightStatuses() {
        return flightStatuses;
    }

    public List<SafetyViolation> violations() {
        return violations;
    }
}