package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.persistence.impl.jpa.dto.FlightRouteDTO;
import eapli.aicontrol.persistence.impl.jpa.mapper.FlightRouteMapper;
import org.junit.jupiter.api.Test;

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
}
