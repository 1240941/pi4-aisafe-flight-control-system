package eapli.aicontrol.flightplanmanagement.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registered flight plan (US080). Distinct from {@link ImportedFlightPlan} (US121 file import summary).
 * Persisted in {@code REGISTERED_FLIGHT_PLAN}.
 */
public class FlightPlan implements Serializable {

    private final String flightDesignator;
    private final String routeName;
    private final String aircraftRegistration;
    private final LocalDateTime departureDateTime;
    private final double fuelLoad;
    private final String pilotEmail;
    private final PlanStatus status;
    private final PlanTestStatus testStatus;

    public FlightPlan(
            final String flightDesignator,
            final String routeName,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String pilotEmail,
            final PlanStatus status,
            final PlanTestStatus testStatus) {
        this.flightDesignator = requireNonBlank(flightDesignator, "flightDesignator");
        this.routeName = requireNonBlank(routeName, "routeName");
        this.aircraftRegistration = requireNonBlank(aircraftRegistration, "aircraftRegistration");
        this.departureDateTime = Objects.requireNonNull(departureDateTime, "departureDateTime must not be null");
        this.fuelLoad = fuelLoad;
        this.pilotEmail = requireNonBlank(pilotEmail, "pilotEmail");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.testStatus = Objects.requireNonNull(testStatus, "testStatus must not be null");
        validate();
    }

    public void validate() {
        if (fuelLoad <= 0) {
            throw new IllegalArgumentException("fuel load must be positive");
        }
    }

    public String flightDesignator() {
        return flightDesignator;
    }

    public String routeName() {
        return routeName;
    }

    public String aircraftRegistration() {
        return aircraftRegistration;
    }

    public LocalDateTime departureDateTime() {
        return departureDateTime;
    }

    public double fuelLoad() {
        return fuelLoad;
    }

    public String pilotEmail() {
        return pilotEmail;
    }

    public PlanStatus status() {
        return status;
    }

    public PlanTestStatus testStatus() {
        return testStatus;
    }

    public FlightPlan withStatus(final PlanStatus newStatus, final PlanTestStatus newTestStatus) {
        return new FlightPlan(
                flightDesignator,
                routeName,
                aircraftRegistration,
                departureDateTime,
                fuelLoad,
                pilotEmail,
                newStatus,
                newTestStatus);
    }

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
