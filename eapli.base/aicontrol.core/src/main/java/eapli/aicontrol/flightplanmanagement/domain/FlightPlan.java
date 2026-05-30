package eapli.aicontrol.flightplanmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Registered flight plan (US080). Distinct from {@link ImportedFlightPlan} (US121 file import summary).
 * Persisted in {@code REGISTERED_FLIGHT_PLAN}.
 */
@Entity
@Table(name = "REGISTERED_FLIGHT_PLAN")
public class FlightPlan implements Serializable {

    @Id
    @Column(name = "flight_designator", nullable = false, length = 32)
    private String flightDesignator;

    @Column(name = "route_name", nullable = false, length = 64)
    private String routeName;

    @Column(name = "aircraft_registration", nullable = false, length = 32)
    private String aircraftRegistration;

    @Column(name = "departure_date_time", nullable = false)
    private LocalDateTime departureDateTime;

    @Column(name = "fuel_load", nullable = false)
    private double fuelLoad;

    @Column(name = "pilot_email", nullable = false, length = 255)
    private String pilotEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_status", nullable = false, length = 32)
    private PlanStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_test_status", nullable = false, length = 32)
    private PlanTestStatus testStatus;

    protected FlightPlan() {
        // JPA
    }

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

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
