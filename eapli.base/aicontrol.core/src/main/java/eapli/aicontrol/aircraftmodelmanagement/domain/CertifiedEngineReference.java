package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

/**
 * Certified engine option for an aircraft model: composite key matches {@code EngineModel} (name + manufacturer).
 */
@Embeddable
public class CertifiedEngineReference {

    @Column(name = "engine_model_name", nullable = false, length = 120)
    private String engineModelName;

    @Column(name = "engine_manufacturer_name", nullable = false, length = 120)
    private String engineManufacturerName;

    protected CertifiedEngineReference() {
        // for ORM
    }

    public CertifiedEngineReference(final String engineModelName, final String engineManufacturerName) {
        if (engineModelName == null || engineModelName.trim().isEmpty()) {
            throw new IllegalArgumentException("engine model name must not be blank");
        }
        if (engineManufacturerName == null || engineManufacturerName.trim().isEmpty()) {
            throw new IllegalArgumentException("engine manufacturer name must not be blank");
        }
        this.engineModelName = engineModelName.trim();
        this.engineManufacturerName = engineManufacturerName.trim();
    }

    public String engineModelName() {
        return engineModelName;
    }

    public String engineManufacturerName() {
        return engineManufacturerName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CertifiedEngineReference that)) {
            return false;
        }
        return Objects.equals(engineModelName, that.engineModelName)
                && Objects.equals(engineManufacturerName, that.engineManufacturerName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(engineModelName, engineManufacturerName);
    }
}
