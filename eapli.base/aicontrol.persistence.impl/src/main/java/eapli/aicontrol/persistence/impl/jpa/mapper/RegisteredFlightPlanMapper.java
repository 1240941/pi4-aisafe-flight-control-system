package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.persistence.impl.jpa.dto.RegisteredFlightPlanDTO;

public final class RegisteredFlightPlanMapper {

    private RegisteredFlightPlanMapper() {
    }

    public static FlightPlan toDomain(final RegisteredFlightPlanDTO dto) {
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
                dto.planStatus(),
                dto.planTestStatus());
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
                plan.status(),
                plan.testStatus());
    }
}
