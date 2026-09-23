package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.persistence.impl.jpa.dto.FlightRouteDTO;

public final class FlightRouteMapper {

    private FlightRouteMapper() {
    }

    public static FlightRoute toDomain(final FlightRouteDTO dto) {
        if (dto == null) {
            return null;
        }
        return new FlightRoute(
                dto.routeName(),
                dto.companyName(),
                dto.departureIata(),
                dto.departureIcao(),
                dto.arrivalIata(),
                dto.arrivalIcao(),
                dto.status(),
                dto.deactivationEffectiveDate());
    }

    public static FlightRouteDTO toDto(final FlightRoute route) {
        if (route == null) {
            return null;
        }
        return new FlightRouteDTO(
                route.routeName(),
                route.companyName(),
                route.departureIata(),
                route.departureIcao(),
                route.arrivalIata(),
                route.arrivalIcao(),
                route.status(),
                route.deactivationEffectiveDate().orElse(null));
    }
}
