package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Natural key for an aircraft model: model name and aircraft manufacturer.
 */
@Embeddable
public class AircraftModelId {

    /**
     * Placeholder manufacturer for aggregates created with only the model name (pre-US055 compatibility).
     * Prefer an explicit manufacturer for new registrations.
     */
    public static final String LEGACY_UNSPECIFIED_MANUFACTURER = "\u2014";

    @Column(name = "model_name", nullable = false, length = 120)
    private String modelName;

    @Column(name = "manufacturer_name", nullable = false, length = 120)
    private String manufacturerName;

    protected AircraftModelId() {
        // for ORM
    }

    /**
     * Legacy constructor: uses {@link #LEGACY_UNSPECIFIED_MANUFACTURER} as manufacturer.
     * Prefer {@link #AircraftModelId(String, String)} for US055.
     */
    public AircraftModelId(final String modelName) {
        this(modelName, LEGACY_UNSPECIFIED_MANUFACTURER);
    }

    public AircraftModelId(final String modelName, final String manufacturerName) {
        this.modelName = normalize(modelName, "modelName");
        this.manufacturerName = normalize(manufacturerName, "manufacturerName");
    }

    private static String normalize(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    public String modelName() {
        return modelName;
    }

    public String manufacturerName() {
        return manufacturerName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AircraftModelId that)) {
            return false;
        }
        return Objects.equals(modelName, that.modelName)
                && Objects.equals(manufacturerName, that.manufacturerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName, manufacturerName);
    }
}
