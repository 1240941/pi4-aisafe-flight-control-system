package eapli.aicontrol.enginemodelmanagement.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.Objects;

@Entity
@Table(name = "ENGINE_MODEL", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"model_name", "manufacturer_name"})
})
public class EngineModel {
    @EmbeddedId
    private EngineModelId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private EngineType type;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "power", nullable = false))
    private Power power;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "fuel", nullable = false))
    private FuelType fuel;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "efficiency", nullable = false))
    private Efficiency efficiency;

    protected EngineModel() {
        // for ORM
    }

    public EngineModel(final String name, final String manufacturerName, final EngineType type,
                       final double power, final String fuel, final double efficiency) {
        this.id = new EngineModelId(name, manufacturerName);
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.power = new Power(power);
        this.fuel = new FuelType(fuel);
        this.efficiency = new Efficiency(efficiency);
    }

    public String name() {
        return id.modelName();
    }

    public String manufacturerName() {
        return id.manufacturerName();
    }

    public EngineType type() {
        return type;
    }

    public double power() {
        return power.value();
    }

    public String fuel() {
        return fuel.value();
    }

    public double efficiency() {
        return efficiency.value();
    }
}
