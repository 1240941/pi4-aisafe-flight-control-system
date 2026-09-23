package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "AIRCRAFT_MODEL")
public class AircraftModelDTO {

    @EmbeddedId
    private AircraftModelIdDTO id;

    @Enumerated(EnumType.STRING)
    @Column(name = "aircraft_type", nullable = false, length = 40)
    private AircraftType type;

    @Column(name = "max_passenger_seats", nullable = false)
    private int maxPassengerSeats;

    @Column(name = "max_fuel_capacity", nullable = false)
    private double maxFuelCapacity;

    @Column(name = "max_range", nullable = false)
    private double maxRange;

    @Column(name = "operating_empty_weight", nullable = false)
    private double operatingEmptyWeight;

    @Column(name = "max_takeoff_weight", nullable = false)
    private double maxTakeoffWeight;

    @Column(name = "max_landing_weight", nullable = false)
    private double maxLandingWeight;

    @Column(name = "lift_coefficient", nullable = false)
    private double liftCoefficient;

    @Column(name = "drag_coefficient", nullable = false)
    private double dragCoefficient;

    @Column(name = "wing_area", nullable = false)
    private double wingArea;

    @Column(name = "service_ceiling", nullable = false)
    private double serviceCeiling;

    @Column(name = "cruise_speed", nullable = false)
    private double cruiseSpeed;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "AIRCRAFT_MODEL_CERTIFIED_ENGINE",
            joinColumns = {
                    @JoinColumn(name = "aircraft_model_name", referencedColumnName = "model_name"),
                    @JoinColumn(name = "aircraft_manufacturer_name", referencedColumnName = "manufacturer_name")
            }
    )
    private Set<CertifiedEngineReferenceDTO> certifiedEngines = new LinkedHashSet<>();

    protected AircraftModelDTO() {
        // JPA
    }

    public AircraftModelDTO(
            final String modelName,
            final String manufacturerName,
            final AircraftType type,
            final int maxPassengerSeats,
            final double maxFuelCapacity,
            final double maxRange,
            final double operatingEmptyWeight,
            final double maxTakeoffWeight,
            final double maxLandingWeight,
            final double liftCoefficient,
            final double dragCoefficient,
            final double wingArea,
            final double serviceCeiling,
            final double cruiseSpeed,
            final Set<CertifiedEngineReferenceDTO> certifiedEngines) {
        this.id = new AircraftModelIdDTO(modelName, manufacturerName);
        this.type = type;
        this.maxPassengerSeats = maxPassengerSeats;
        this.maxFuelCapacity = maxFuelCapacity;
        this.maxRange = maxRange;
        this.operatingEmptyWeight = operatingEmptyWeight;
        this.maxTakeoffWeight = maxTakeoffWeight;
        this.maxLandingWeight = maxLandingWeight;
        this.liftCoefficient = liftCoefficient;
        this.dragCoefficient = dragCoefficient;
        this.wingArea = wingArea;
        this.serviceCeiling = serviceCeiling;
        this.cruiseSpeed = cruiseSpeed;
        if (certifiedEngines != null) {
            this.certifiedEngines = new LinkedHashSet<>(certifiedEngines);
        }
    }

    public AircraftModelIdDTO id() {
        return id;
    }

    public AircraftType type() {
        return type;
    }

    public int maxPassengerSeats() {
        return maxPassengerSeats;
    }

    public double maxFuelCapacity() {
        return maxFuelCapacity;
    }

    public double maxRange() {
        return maxRange;
    }

    public double operatingEmptyWeight() {
        return operatingEmptyWeight;
    }

    public double maxTakeoffWeight() {
        return maxTakeoffWeight;
    }

    public double maxLandingWeight() {
        return maxLandingWeight;
    }

    public double liftCoefficient() {
        return liftCoefficient;
    }

    public double dragCoefficient() {
        return dragCoefficient;
    }

    public double wingArea() {
        return wingArea;
    }

    public double serviceCeiling() {
        return serviceCeiling;
    }

    public double cruiseSpeed() {
        return cruiseSpeed;
    }

    public Set<CertifiedEngineReferenceDTO> certifiedEngines() {
        return certifiedEngines;
    }
}
