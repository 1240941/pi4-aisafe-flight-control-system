package eapli.aicontrol.aircraftmodelmanagement.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "AIRCRAFT_MODEL", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"model_name"})
})
public class AircraftModel {
    @EmbeddedId
    private AircraftModelId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "aircraft_type", nullable = false)
    private AircraftType type;

    @ElementCollection
    @CollectionTable(name = "AIRCRAFT_MODEL_CERTIFIED_ENGINE",
            joinColumns = @JoinColumn(name = "aircraft_model_name", referencedColumnName = "model_name"))
    private Set<CertifiedEngineName> certifiedEngineNames = new HashSet<>();

    protected AircraftModel() {
        // for ORM
    }

    public AircraftModel(final String modelName, final AircraftType type) {
        if (type == null) {
            throw new IllegalArgumentException("type must not be null");
        }
        this.id = new AircraftModelId(modelName);
        this.type = type;
    }

    public void addCertifiedEngine(final String engineModelName) {
        if (!certifiedEngineNames.add(new CertifiedEngineName(engineModelName))) {
            throw new IllegalArgumentException("engine model already certified for this aircraft model");
        }
    }

    public String modelName() {
        return id.modelName();
    }

    public AircraftType type() {
        return type;
    }
}
