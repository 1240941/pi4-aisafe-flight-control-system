package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class CertifiedEngineReferenceDTO {

    @Column(name = "engine_model_name", nullable = false, length = 120)
    private String engineModelName;

    @Column(name = "engine_manufacturer_name", nullable = false, length = 120)
    private String engineManufacturerName;

    protected CertifiedEngineReferenceDTO() {
        // JPA
    }

    public CertifiedEngineReferenceDTO(final String engineModelName, final String engineManufacturerName) {
        this.engineModelName = engineModelName;
        this.engineManufacturerName = engineManufacturerName;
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
        if (!(o instanceof CertifiedEngineReferenceDTO that)) {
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
