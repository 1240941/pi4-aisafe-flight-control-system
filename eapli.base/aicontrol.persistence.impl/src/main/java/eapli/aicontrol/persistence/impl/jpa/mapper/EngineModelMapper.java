package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.persistence.impl.jpa.dto.EngineModelDTO;

public final class EngineModelMapper {

    private EngineModelMapper() {
    }

    public static EngineModel toDomain(final EngineModelDTO dto) {
        if (dto == null) {
            return null;
        }
        return new EngineModel(
                dto.id().modelName(),
                dto.id().manufacturerName(),
                dto.type(),
                dto.power(),
                dto.fuel(),
                dto.efficiency());
    }

    public static EngineModelDTO toDto(final EngineModel model) {
        if (model == null) {
            return null;
        }
        return new EngineModelDTO(
                model.name(),
                model.manufacturerName(),
                model.type(),
                model.power(),
                model.fuel(),
                model.efficiency());
    }
}
