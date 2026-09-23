package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModelId;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.persistence.impl.jpa.dto.AircraftModelDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.CertifiedEngineReferenceDTO;

import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public final class AircraftModelMapper {

    private AircraftModelMapper() {
    }

    public static AircraftModel toDomain(final AircraftModelDTO dto) {
        if (dto == null) {
            return null;
        }
        return AircraftModel.restore(
                new AircraftModelId(dto.id().modelName(), dto.id().manufacturerName()),
                dto.type(),
                dto.maxPassengerSeats(),
                dto.maxFuelCapacity(),
                dto.maxRange(),
                dto.operatingEmptyWeight(),
                dto.maxTakeoffWeight(),
                dto.maxLandingWeight(),
                dto.liftCoefficient(),
                dto.dragCoefficient(),
                dto.wingArea(),
                dto.serviceCeiling(),
                dto.cruiseSpeed(),
                dto.certifiedEngines().stream()
                        .map(AircraftModelMapper::toDomainEngineRef)
                        .collect(Collectors.toCollection(LinkedHashSet::new)));
    }

    public static AircraftModelDTO toDto(final AircraftModel model) {
        if (model == null) {
            return null;
        }
        return new AircraftModelDTO(
                model.modelName(),
                model.manufacturerName(),
                model.type(),
                model.maxPassengerSeats(),
                model.maxFuelCapacity(),
                model.maxRange(),
                model.operatingEmptyWeight(),
                model.maxTakeoffWeight(),
                model.maxLandingWeight(),
                model.liftCoefficient(),
                model.dragCoefficient(),
                model.wingArea(),
                model.serviceCeiling(),
                model.cruiseSpeed(),
                model.certifiedEngines().stream()
                        .map(AircraftModelMapper::toDtoEngineRef)
                        .collect(Collectors.toCollection(LinkedHashSet::new)));
    }

    private static CertifiedEngineReference toDomainEngineRef(final CertifiedEngineReferenceDTO dto) {
        return new CertifiedEngineReference(dto.engineModelName(), dto.engineManufacturerName());
    }

    private static CertifiedEngineReferenceDTO toDtoEngineRef(final CertifiedEngineReference ref) {
        return new CertifiedEngineReferenceDTO(ref.engineModelName(), ref.engineManufacturerName());
    }
}
