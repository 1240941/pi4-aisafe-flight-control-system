package eapli.aicontrol.fleetmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Aircraft instance belonging to an air transport company's fleet (US072 family).
 * Persisted in {@code FLEET_AIRCRAFT}; {@link #maxPassengerSeats} is filled from {@code AIRCRAFT_MODEL} on read.
 */
@Entity
@Table(name = "FLEET_AIRCRAFT")
public class FleetAircraft implements Serializable {

    @Id
    @Column(name = "registration", nullable = false, length = 32)
    private String registration;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "model_name", nullable = false, length = 120)
    private String modelName;

    @Column(name = "manufacturer_name", nullable = false, length = 120)
    private String manufacturerName;

    /**
     * Not stored on {@code FLEET_AIRCRAFT}; set when listing via join to {@code AIRCRAFT_MODEL}.
     */
    @Transient
    private int maxPassengerSeats;

    @Column(name = "manufacture_date", nullable = false)
    private LocalDate manufactureDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "operational_status", nullable = false, length = 32)
    private OperationalStatus operationalStatus;

    protected FleetAircraft() {
        // JPA
    }

    public FleetAircraft(final String registration, final String companyName, final String modelName,
                         final String manufacturerName, final int maxPassengerSeats,
                         final LocalDate manufactureDate, final OperationalStatus operationalStatus) {
        this.registration = Objects.requireNonNull(registration, "registration").trim();
        this.companyName = Objects.requireNonNull(companyName, "companyName").trim();
        this.modelName = Objects.requireNonNull(modelName, "modelName").trim();
        this.manufacturerName = Objects.requireNonNull(manufacturerName, "manufacturerName").trim();
        this.maxPassengerSeats = maxPassengerSeats;
        this.manufactureDate = Objects.requireNonNull(manufactureDate, "manufactureDate");
        this.operationalStatus = Objects.requireNonNull(operationalStatus, "operationalStatus");
        if (this.registration.isEmpty() || this.companyName.isEmpty()) {
            throw new IllegalArgumentException("registration and company name must not be blank");
        }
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
