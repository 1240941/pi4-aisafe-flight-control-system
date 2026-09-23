package eapli.aicontrol.persistence.impl.jpa.dto;

import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "ENGINE_MODEL", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"model_name", "manufacturer_name"})
})
public class EngineModelDTO {

    @EmbeddedId
    private EngineModelIdDTO id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 40)
    private EngineType type;

    @Column(name = "power", nullable = false)
    private double power;

    @Column(name = "fuel", nullable = false, length = 80)
    private String fuel;

    @Column(name = "efficiency", nullable = false)
    private double efficiency;

    protected EngineModelDTO() {
        // JPA
    }

    public EngineModelDTO(
            final String modelName,
            final String manufacturerName,
            final EngineType type,
            final double power,
            final String fuel,
            final double efficiency) {
        this.id = new EngineModelIdDTO(modelName, manufacturerName);
        this.type = type;
        this.power = power;
        this.fuel = fuel;
        this.efficiency = efficiency;
    }

    public EngineModelIdDTO id() {
        return id;
    }

    public EngineType type() {
        return type;
    }

    public double power() {
        return power;
    }

    public String fuel() {
        return fuel;
    }

    public double efficiency() {
        return efficiency;
    }
}
