package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.persistence.impl.jpa.dto.RegisteredFlightPlanDTO;

import java.util.List;

public final class RegisteredFlightPlanMapper {

    private RegisteredFlightPlanMapper() {
    }

    public static FlightPlan toDomain(final RegisteredFlightPlanDTO dto) {
        return toDomain(dto, List.of());
    }

    public static FlightPlan toDomain(final RegisteredFlightPlanDTO dto, final List<Long> weatherDataIds) {
        if (dto == null) {
            return null;
        }
        return new FlightPlan(
                dto.flightDesignator(),
                dto.routeName(),
                dto.aircraftRegistration(),
                dto.departureDateTime(),
                dto.fuelLoad(),
                dto.pilotEmail(),
                dto.dslContent(),
                dto.planStatus(),
                dto.planTestStatus(),
                weatherDataIds);
    }

    public static RegisteredFlightPlanDTO toDto(final FlightPlan plan) {
        if (plan == null) {
            return null;
        }
        return new RegisteredFlightPlanDTO(
                plan.flightDesignator(),
                plan.routeName(),
                plan.aircraftRegistration(),
                plan.departureDateTime(),
                plan.fuelLoad(),
                plan.pilotEmail(),
                plan.dslContent(),
                plan.status(),
                plan.testStatus());
    }
}
