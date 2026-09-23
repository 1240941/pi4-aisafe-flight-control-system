package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "FLEET_AIRCRAFT")
public class FleetAircraftDTO {

    @Id
    @Column(name = "registration", nullable = false, length = 32)
    private String registration;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "model_name", nullable = false, length = 120)
    private String modelName;

    @Column(name = "manufacturer_name", nullable = false, length = 120)
    private String manufacturerName;

    @Column(name = "manufacture_date", nullable = false)
    private LocalDate manufactureDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "operational_status", nullable = false, length = 32)
    private OperationalStatus operationalStatus;

    @Column(name = "country_iso_code", nullable = false, length = 2)
    private String countryIsoCode;

    @Column(name = "engine_model_name", nullable = false, length = 120)
    private String engineModelName;

    @Column(name = "engine_manufacturer_name", nullable = false, length = 120)
    private String engineManufacturerName;

    @Column(name = "economy_seats", nullable = false)
    private int economySeats;

    @Column(name = "business_seats", nullable = false)
    private int businessSeats;

    @Column(name = "first_seats", nullable = false)
    private int firstSeats;

    protected FleetAircraftDTO() {
        // JPA
    }

    public FleetAircraftDTO(
            final String registration,
            final String companyName,
            final String modelName,
            final String manufacturerName,
            final LocalDate manufactureDate,
            final OperationalStatus operationalStatus,
            final String countryIsoCode,
            final String engineModelName,
            final String engineManufacturerName,
            final int economySeats,
            final int businessSeats,
            final int firstSeats) {
        this.registration = registration;
        this.companyName = companyName;
        this.modelName = modelName;
        this.manufacturerName = manufacturerName;
        this.manufactureDate = manufactureDate;
        this.operationalStatus = operationalStatus;
        this.countryIsoCode = countryIsoCode;
        this.engineModelName = engineModelName;
        this.engineManufacturerName = engineManufacturerName;
        this.economySeats = economySeats;
        this.businessSeats = businessSeats;
        this.firstSeats = firstSeats;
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
}
