package eapli.aicontrol.persistence.impl.jpa.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class AircraftModelIdDTO implements Serializable {

    @Column(name = "model_name", nullable = false, length = 120)
    private String modelName;

    @Column(name = "manufacturer_name", nullable = false, length = 120)
    private String manufacturerName;

    protected AircraftModelIdDTO() {
        // JPA
    }

    public AircraftModelIdDTO(final String modelName, final String manufacturerName) {
        this.modelName = modelName;
        this.manufacturerName = manufacturerName;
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
        if (!(o instanceof AircraftModelIdDTO that)) {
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
