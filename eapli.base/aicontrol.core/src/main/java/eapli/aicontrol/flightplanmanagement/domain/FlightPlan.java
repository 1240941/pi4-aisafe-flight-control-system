package eapli.aicontrol.flightplanmanagement.domain;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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
    private final String dslContent;
    private final PlanStatus status;
    private final PlanTestStatus testStatus;
    private final List<Long> weatherDataIds;

    public FlightPlan(
            final String flightDesignator,
            final String routeName,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String pilotEmail,
            final PlanStatus status,
            final PlanTestStatus testStatus) {
        this(flightDesignator, routeName, aircraftRegistration, departureDateTime, fuelLoad, pilotEmail,
                null, status, testStatus, List.of());
    }

    public FlightPlan(
            final String flightDesignator,
            final String routeName,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String pilotEmail,
            final PlanStatus status,
            final PlanTestStatus testStatus,
            final List<Long> weatherDataIds) {
        this(flightDesignator, routeName, aircraftRegistration, departureDateTime, fuelLoad, pilotEmail,
                null, status, testStatus, weatherDataIds);
    }

    public FlightPlan(
            final String flightDesignator,
            final String routeName,
            final String aircraftRegistration,
            final LocalDateTime departureDateTime,
            final double fuelLoad,
            final String pilotEmail,
            final String dslContent,
            final PlanStatus status,
            final PlanTestStatus testStatus,
            final List<Long> weatherDataIds) {
        this.flightDesignator = requireNonBlank(flightDesignator, "flightDesignator");
        this.routeName = requireNonBlank(routeName, "routeName");
        this.aircraftRegistration = requireNonBlank(aircraftRegistration, "aircraftRegistration");
        this.departureDateTime = Objects.requireNonNull(departureDateTime, "departureDateTime must not be null");
        this.fuelLoad = fuelLoad;
        this.pilotEmail = requireNonBlank(pilotEmail, "pilotEmail");
        this.dslContent = normalizeDslContent(dslContent);
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.testStatus = Objects.requireNonNull(testStatus, "testStatus must not be null");
        this.weatherDataIds = weatherDataIds == null || weatherDataIds.isEmpty()
                ? List.of()
                : List.copyOf(weatherDataIds);
        validate();
    }

    public void validate() {
        if (fuelLoad <= 0) {
            throw new IllegalArgumentException("fuel load must be positive");
        }
    }

    public FlightPlan voidTestDueToWeatherChange() {
        final PlanTestStatus newTestStatus = testStatus == PlanTestStatus.TESTED
                ? PlanTestStatus.VOIDED_BY_WEATHER
                : testStatus;
        final PlanStatus newStatus = status == PlanStatus.VALIDATED ? PlanStatus.DRAFT : status;
        return copyWith(newStatus, newTestStatus, dslContent, weatherDataIds);
    }

    public FlightPlan associateWeatherDataId(final long weatherDataId) {
        if (weatherDataId <= 0) {
            throw new IllegalArgumentException("weather data id must be positive");
        }
        final List<Long> updated = new ArrayList<>(weatherDataIds);
        updated.add(weatherDataId);
        return copyWith(status, testStatus, dslContent, List.copyOf(updated));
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

    public String dslContent() {
        return dslContent;
    }

    public PlanStatus status() {
        return status;
    }

    public PlanTestStatus testStatus() {
        return testStatus;
    }

    public List<Long> weatherDataIds() {
        return weatherDataIds;
    }

    public FlightPlan withStatus(final PlanStatus newStatus, final PlanTestStatus newTestStatus) {
        return copyWith(newStatus, newTestStatus, dslContent, weatherDataIds);
    }

    private FlightPlan copyWith(final PlanStatus newStatus,
                                final PlanTestStatus newTestStatus,
                                final String newDslContent,
                                final List<Long> ids) {
        return new FlightPlan(
                flightDesignator,
                routeName,
                aircraftRegistration,
                departureDateTime,
                fuelLoad,
                pilotEmail,
                newDslContent,
                newStatus,
                newTestStatus,
                ids);
    }

    private static String normalizeDslContent(final String dslContent) {
        if (dslContent == null || dslContent.isBlank()) {
            return null;
        }
        return dslContent;
    }

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
