package eapli.aicontrol.fleetmanagement.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;
import java.util.Objects;

/**
 * Aircraft instance belonging to an air transport company's fleet (US070 / US072 family).
 * {@link #maxPassengerSeats} is filled from {@code AIRCRAFT_MODEL} on read.
 */
public class FleetAircraft implements Serializable {

    private String registration;
    private String companyName;
    private String modelName;
    private String manufacturerName;
    private int maxPassengerSeats;
    private LocalDate manufactureDate;
    private OperationalStatus operationalStatus;
    private String countryIsoCode;
    private String engineModelName;
    private String engineManufacturerName;
    private int economySeats;
    private int businessSeats;
    private int firstSeats;

    protected FleetAircraft() {
    }

    public FleetAircraft(final String registration, final String companyName, final String modelName,
                         final String manufacturerName, final int maxPassengerSeats,
                         final LocalDate manufactureDate, final OperationalStatus operationalStatus,
                         final String countryIsoCode, final String engineModelName,
                         final String engineManufacturerName,
                         final int economySeats, final int businessSeats, final int firstSeats) {
        this.registration = Objects.requireNonNull(registration, "registration").trim();
        this.companyName = Objects.requireNonNull(companyName, "companyName").trim();
        this.modelName = Objects.requireNonNull(modelName, "modelName").trim();
        this.manufacturerName = Objects.requireNonNull(manufacturerName, "manufacturerName").trim();
        this.maxPassengerSeats = maxPassengerSeats;
        this.manufactureDate = Objects.requireNonNull(manufactureDate, "manufactureDate");
        this.operationalStatus = Objects.requireNonNull(operationalStatus, "operationalStatus");
        this.countryIsoCode = normalizeCountryIso(countryIsoCode);
        this.engineModelName = Objects.requireNonNull(engineModelName, "engineModelName").trim();
        this.engineManufacturerName = Objects.requireNonNull(engineManufacturerName, "engineManufacturerName").trim();
        if (this.registration.isEmpty() || this.companyName.isEmpty()) {
            throw new IllegalArgumentException("registration and company name must not be blank");
        }
        if (this.engineModelName.isEmpty() || this.engineManufacturerName.isEmpty()) {
            throw new IllegalArgumentException("engine model and manufacturer must not be blank");
        }
        if (economySeats < 0 || businessSeats < 0 || firstSeats < 0) {
            throw new IllegalArgumentException("seat counts must not be negative");
        }
        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstSeats = firstSeats;
        final int total = totalPassengerSeatsConfigured();
        if (total < 1) {
            throw new IllegalArgumentException("at least one passenger seat must be configured");
        }
        if (maxPassengerSeats > 0 && total > maxPassengerSeats) {
            throw new IllegalArgumentException("total seats must not exceed aircraft model capacity");
        }
    }

    private static String normalizeCountryIso(final String countryIsoCode) {
        if (countryIsoCode == null || countryIsoCode.trim().isEmpty()) {
            throw new IllegalArgumentException("countryIsoCode must not be blank");
        }
        final String t = countryIsoCode.trim().toUpperCase(Locale.ROOT);
        if (t.length() != 2 || !t.chars().allMatch(Character::isLetter)) {
            throw new IllegalArgumentException("countryIsoCode must be a 2-letter ISO code");
        }
        return t;
    }

    public String registration() {
        return registration;
    }

    public String companyName() {
        return companyName;
    }

    public String modelName() {
        return modelName;
    }

    public String manufacturerName() {
        return manufacturerName;
    }

    public int maxPassengerSeats() {
        return maxPassengerSeats;
    }

    public LocalDate manufactureDate() {
        return manufactureDate;
    }

    public OperationalStatus operationalStatus() {
        return operationalStatus;
    }

    public String countryIsoCode() {
        return countryIsoCode;
    }

    public String engineModelName() {
        return engineModelName;
    }

    public String engineManufacturerName() {
        return engineManufacturerName;
    }

    public int economySeats() {
        return economySeats;
    }

    public int businessSeats() {
        return businessSeats;
    }

    public int firstSeats() {
        return firstSeats;
    }

    public int totalPassengerSeatsConfigured() {
        return economySeats + businessSeats + firstSeats;
    }

    public void decommission() {
        if (operationalStatus == OperationalStatus.RETIRED) {
            throw new IllegalStateException("aircraft is already retired");
        }
        operationalStatus = OperationalStatus.RETIRED;
    }

    /**
     * Completed whole years between manufacture date and the given calendar date (US072d).
     */
    public int ageInYearsAt(final LocalDate today) {
        Objects.requireNonNull(today, "today");
        return Period.between(manufactureDate, today).getYears();
    }
}
