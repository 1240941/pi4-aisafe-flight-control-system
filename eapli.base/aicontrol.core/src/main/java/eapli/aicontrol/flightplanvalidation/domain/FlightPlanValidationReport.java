package eapli.aicontrol.flightplanvalidation.domain;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Outcome of a US085 validation run.
 */
public final class FlightPlanValidationReport {

    private final boolean ok;
    private final String flightDesignator;
    private final Instant executedAt;
    private final Optional<String> weatherSnapshotId;
    private final List<ValidationIssue> issues;
    private final Optional<FlightPlan> updatedPlan;

    public FlightPlanValidationReport(
            final boolean ok,
            final String flightDesignator,
            final Instant executedAt,
            final Optional<String> weatherSnapshotId,
            final List<ValidationIssue> issues,
            final Optional<FlightPlan> updatedPlan) {
        this.ok = ok;
        this.flightDesignator = Objects.requireNonNull(flightDesignator, "flightDesignator must not be null");
        this.executedAt = Objects.requireNonNull(executedAt, "executedAt must not be null");
        this.weatherSnapshotId = weatherSnapshotId == null ? Optional.empty() : weatherSnapshotId;
        this.issues = List.copyOf(Objects.requireNonNull(issues, "issues must not be null"));
        this.updatedPlan = updatedPlan == null ? Optional.empty() : updatedPlan;
    }

    public boolean ok() {
        return ok;
    }

    public String flightDesignator() {
        return flightDesignator;
    }

    public Instant executedAt() {
        return executedAt;
    }

    public Optional<String> weatherSnapshotId() {
        return weatherSnapshotId;
    }

    public List<ValidationIssue> issues() {
        return issues;
    }

    public Optional<FlightPlan> updatedPlan() {
        return updatedPlan;
    }
}
