package eapli.aicontrol.flightplanvalidation.domain;

import java.util.Objects;

/**
 * Single validation finding for US085 reports (AC2, AC6).
 */
public final class ValidationIssue {

    private final String code;
    private final String message;
    private final String scope;

    public ValidationIssue(final String code, final String message, final String scope) {
        this.code = Objects.requireNonNull(code, "code must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.scope = Objects.requireNonNull(scope, "scope must not be null");
    }

    public static ValidationIssue of(final String code, final String message, final String scope) {
        return new ValidationIssue(code, message, scope);
    }

    public String code() {
        return code;
    }

    public String message() {
        return message;
    }

    public String scope() {
        return scope;
    }
}
