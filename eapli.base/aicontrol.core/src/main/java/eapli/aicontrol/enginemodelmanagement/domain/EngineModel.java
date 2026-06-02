package eapli.aicontrol.enginemodelmanagement.domain;

import java.util.Objects;

public class EngineModel {
    private EngineModelId id;
    private EngineType type;
    private Power power;
    private FuelType fuel;
    private Efficiency efficiency;

    protected EngineModel() {
        // for frameworks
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
