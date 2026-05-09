package eapli.aicontrol.aircraftmodelmanagement.domain;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Aircraft model aggregate (US055).
 */
public class AircraftModel implements Serializable {

    /**
     * @see AircraftModelId#LEGACY_UNSPECIFIED_MANUFACTURER
     */
    public static final String LEGACY_UNSPECIFIED_MANUFACTURER = AircraftModelId.LEGACY_UNSPECIFIED_MANUFACTURER;

    private final AircraftModelId id;
    private final AircraftType type;
    private final int maxPassengerSeats;
    private final double maxFuelCapacity;
    private final double maxRange;
    private final double operatingEmptyWeight;
    private final double maxTakeoffWeight;
    private final double maxLandingWeight;
    private final double liftCoefficient;
    private final double dragCoefficient;
    private final double wingArea;
    private final double serviceCeiling;
    private final double cruiseSpeed;
    private final Set<CertifiedEngineReference> certifiedEngines = new LinkedHashSet<>();

    /**
     * Legacy constructor (model name + type only). Uses {@link #LEGACY_UNSPECIFIED_MANUFACTURER} and minimal
     * placeholder operational data. Prefer the full constructor for US055.
     */
    public AircraftModel(final String modelName, final AircraftType type) {
        this(modelName, LEGACY_UNSPECIFIED_MANUFACTURER, type,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
    }

    public AircraftModel(final String modelName, final String manufacturerName, final AircraftType type,
                         final int maxPassengerSeats, final double maxFuelCapacity, final double maxRange,
                         final double operatingEmptyWeight, final double maxTakeoffWeight,
                         final double maxLandingWeight,
                         final double liftCoefficient, final double dragCoefficient, final double wingArea,
                         final double serviceCeiling, final double cruiseSpeed,
                         final Collection<CertifiedEngineReference> certifiedEngines) {
        this(new AircraftModelId(modelName, manufacturerName), type, maxPassengerSeats, maxFuelCapacity, maxRange,
                operatingEmptyWeight, maxTakeoffWeight, maxLandingWeight, liftCoefficient, dragCoefficient, wingArea,
                serviceCeiling, cruiseSpeed, certifiedEngines);
    }

    /**
     * Restores a model from persistence (all fields, including certified engines snapshot).
     */
    public static AircraftModel restore(final AircraftModelId id, final AircraftType type,
                                        final int maxPassengerSeats, final double maxFuelCapacity,
                                        final double maxRange,
                                        final double operatingEmptyWeight, final double maxTakeoffWeight,
                                        final double maxLandingWeight,
                                        final double liftCoefficient, final double dragCoefficient,
                                        final double wingArea,
                                        final double serviceCeiling, final double cruiseSpeed,
                                        final Collection<CertifiedEngineReference> certifiedEngines) {
        return new AircraftModel(id, type, maxPassengerSeats, maxFuelCapacity, maxRange, operatingEmptyWeight,
                maxTakeoffWeight, maxLandingWeight, liftCoefficient, dragCoefficient, wingArea, serviceCeiling,
                cruiseSpeed, certifiedEngines);
    }

    private AircraftModel(final AircraftModelId id, final AircraftType type,
                          final int maxPassengerSeats, final double maxFuelCapacity, final double maxRange,
                          final double operatingEmptyWeight, final double maxTakeoffWeight,
                          final double maxLandingWeight,
                          final double liftCoefficient, final double dragCoefficient, final double wingArea,
                          final double serviceCeiling, final double cruiseSpeed,
                          final Collection<CertifiedEngineReference> certifiedEngines) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.id = id;
        this.type = type;
        this.maxPassengerSeats = requirePositiveInt(maxPassengerSeats, "maxPassengerSeats");
        this.maxFuelCapacity = requirePositive(maxFuelCapacity, "maxFuelCapacity");
        this.maxRange = requirePositive(maxRange, "maxRange");
        this.operatingEmptyWeight = requirePositive(operatingEmptyWeight, "operatingEmptyWeight");
        this.maxTakeoffWeight = requirePositive(maxTakeoffWeight, "maxTakeoffWeight");
        this.maxLandingWeight = requirePositive(maxLandingWeight, "maxLandingWeight");
        this.liftCoefficient = requirePositive(liftCoefficient, "liftCoefficient");
        this.dragCoefficient = requirePositive(dragCoefficient, "dragCoefficient");
        this.wingArea = requirePositive(wingArea, "wingArea");
        this.serviceCeiling = requirePositive(serviceCeiling, "serviceCeiling");
        this.cruiseSpeed = requirePositive(cruiseSpeed, "cruiseSpeed");
        if (operatingEmptyWeight > maxTakeoffWeight) {
            throw new IllegalArgumentException("operatingEmptyWeight must not exceed maxTakeoffWeight");
        }
        if (maxLandingWeight > maxTakeoffWeight) {
            throw new IllegalArgumentException("maxLandingWeight must not exceed maxTakeoffWeight");
        }
        for (final CertifiedEngineReference ref : certifiedEngines) {
            if (!this.certifiedEngines.add(ref)) {
                throw new IllegalArgumentException("duplicate certified engine in list: " + ref.engineModelName());
            }
        }
    }

    public void addCertifiedEngine(final String engineModelName, final String engineManufacturerName) {
        final CertifiedEngineReference ref = new CertifiedEngineReference(engineModelName, engineManufacturerName);
        if (!certifiedEngines.add(ref)) {
            throw new IllegalArgumentException("engine model already certified for this aircraft model");
        }
    }

    /**
     * Legacy overload: only the engine model name (manufacturer set to {@link #LEGACY_UNSPECIFIED_MANUFACTURER}).
     * Prefer {@link #addCertifiedEngine(String, String)} for US055.
     */
    public void addCertifiedEngine(final String engineModelName) {
        addCertifiedEngine(engineModelName, LEGACY_UNSPECIFIED_MANUFACTURER);
    }

    public String modelName() {
        return id.modelName();
    }

    public String manufacturerName() {
        return id.manufacturerName();
    }

    public AircraftModelId id() {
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

    public Set<CertifiedEngineReference> certifiedEngines() {
        return Set.copyOf(certifiedEngines);
    }

    /**
     * Domain validation hook (invariants already enforced in constructor; kept for alignment with design SD).
     */
    public void validate() {
        // no-op: constructor is the invariant gate
    }

    private static int requirePositiveInt(final int value, final String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }

    private static double requirePositive(final double value, final String field) {
        if (value <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }
}
