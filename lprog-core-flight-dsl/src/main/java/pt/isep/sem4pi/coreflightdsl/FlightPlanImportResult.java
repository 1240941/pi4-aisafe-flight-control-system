package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Outcome of US121 file import (Core Flight DSL from US120):
 * only {@link #plan()} when {@link #ok()} is true.
 */
public final class FlightPlanImportResult {

    private final boolean ok;
    private final FlightPlanModel plan;
    private final List<ImportIssue> issues;

    private FlightPlanImportResult(final boolean ok, final FlightPlanModel plan, final List<ImportIssue> issues) {
        this.ok = ok;
        this.plan = plan;
        this.issues = issues;
    }

    public static FlightPlanImportResult success(final FlightPlanModel plan) {
        return new FlightPlanImportResult(true, Objects.requireNonNull(plan), List.of());
    }

    public static FlightPlanImportResult failure(final List<ImportIssue> issues) {
        return new FlightPlanImportResult(false, null, List.copyOf(issues));
    }

    public boolean ok() {
        return ok;
    }

    public Optional<FlightPlanModel> plan() {
        return Optional.ofNullable(plan);
    }

    public List<ImportIssue> issues() {
        return issues == null ? List.of() : Collections.unmodifiableList(issues);
    }
}
