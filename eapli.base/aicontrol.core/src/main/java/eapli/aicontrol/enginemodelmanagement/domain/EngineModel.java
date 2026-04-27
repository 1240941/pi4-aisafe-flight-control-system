package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "ENGINE_MODEL")
public class EngineModel {
    @EmbeddedId
    private EngineModelId id;

    @Enumerated(EnumType.STRING)
    private EngineType type;

    private double power;
    private String fuel;
    private double efficiency;

    protected EngineModel() {
        // for ORM
    }

    public EngineModel(final String name, final String manufacturerName, final EngineType type,
                       final double power, final String fuel, final double efficiency) {
        this.id = new EngineModelId(name, manufacturerName);
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.power = power;
        this.fuel = normalizeRequired(fuel, "fuel");
        this.efficiency = efficiency;
        validate();
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    private void validate() {
        if (power <= 0) {
            throw new IllegalArgumentException("power must be positive");
        }
        if (efficiency <= 0) {
            throw new IllegalArgumentException("efficiency must be positive");
        }
    }

    public String name() {
        return id.name();
    }

    public String manufacturerName() {
        return id.manufacturerName();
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
