package eapli.aicontrol.flightplanvalidation.ports;

import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;

import java.util.List;
import java.util.Objects;

public final class PhysicsValidationResult {

    private final boolean ok;
    private final List<ValidationIssue> issues;

    private PhysicsValidationResult(final boolean ok, final List<ValidationIssue> issues) {
        this.ok = ok;
        this.issues = List.copyOf(Objects.requireNonNull(issues, "issues must not be null"));
    }

    public static PhysicsValidationResult success() {
        return new PhysicsValidationResult(true, List.of());
    }

    public static PhysicsValidationResult failure(final List<ValidationIssue> issues) {
        return new PhysicsValidationResult(false, issues);
    }

    public boolean ok() {
        return ok;
    }

    public List<ValidationIssue> issues() {
        return issues;
    }
}
