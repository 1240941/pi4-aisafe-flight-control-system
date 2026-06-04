package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.persistence.impl.jpa.dto.FlightRouteDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.FlightRouteMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FlightRouteMapperTest {

    @Test
    void mapsDomainToDtoAndBack() {
        final FlightRoute route = new FlightRoute(
                "AL301",
                "ALSafe",
                "OPO",
                "LPPR",
                "VSE",
                "LPVZ");

        final FlightRouteDTO dto = FlightRouteMapper.toDto(route);
        final FlightRoute roundTrip = FlightRouteMapper.toDomain(dto);

        assertEquals(route.routeName(), roundTrip.routeName());
        assertEquals(route.companyName(), roundTrip.companyName());
        assertEquals(route.departureIata(), roundTrip.departureIata());
        assertEquals(route.departureIcao(), roundTrip.departureIcao());
        assertEquals(route.arrivalIata(), roundTrip.arrivalIata());
        assertEquals(route.arrivalIcao(), roundTrip.arrivalIcao());
        assertEquals(route.status(), roundTrip.status());
    }

    @Test
    void mapsDeactivationEffectiveDate() {
        final FlightRoute route = new FlightRoute("AL302", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ",
                RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 10, 1));
        final FlightRoute roundTrip = FlightRouteMapper.toDomain(FlightRouteMapper.toDto(route));
        assertEquals(LocalDate.of(2026, 10, 1), roundTrip.deactivationEffectiveDate().orElseThrow());
    }
}
