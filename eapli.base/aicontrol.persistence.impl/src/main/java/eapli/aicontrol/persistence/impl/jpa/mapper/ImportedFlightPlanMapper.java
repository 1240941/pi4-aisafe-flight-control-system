package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.persistence.impl.jpa.dto.ImportedFlightPlanDTO;

import java.util.Optional;

public final class ImportedFlightPlanMapper {

    private ImportedFlightPlanMapper() {
    }

    public static ImportedFlightPlan toDomain(final ImportedFlightPlanDTO dto) {
        if (dto == null) {
            return null;
        }
        return new ImportedFlightPlan(
                dto.flightId(),
                dto.flightKind(),
                dto.legCount(),
                dto.firstDeparture(),
                dto.lastArrival(),
                Optional.ofNullable(dto.sourcePath()));
    }

    public static ImportedFlightPlanDTO toDto(final ImportedFlightPlan plan) {
        if (plan == null) {
            return null;
        }
        return new ImportedFlightPlanDTO(
                plan.flightId(),
                plan.kind(),
                plan.legCount(),
                plan.firstDepartureAirport(),
                plan.lastArrivalAirport(),
                plan.sourcePath().orElse(null));
    }
}
