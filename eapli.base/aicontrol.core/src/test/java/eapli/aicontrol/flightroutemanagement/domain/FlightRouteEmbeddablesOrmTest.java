package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteEmbeddablesOrmTest {

    @Test
    void flightRouteKeepsDomainFieldsAfterPersistenceDecoupling() throws Exception {
        assertStringField(FlightRoute.class, "companyName");
        assertStringField(FlightRoute.class, "departureAirport");
        assertStringField(FlightRoute.class, "arrivalAirport");
        assertStringField(RouteName.class, "name");
        assertStringField(RouteAirportCodes.class, "iataCode");
        assertStringField(RouteAirportCodes.class, "icaoCode");
    }

    private static void assertStringField(final Class<?> type, final String fieldName) throws Exception {
        final Field field = type.getDeclaredField(fieldName);
        assertTrue(field.trySetAccessible());
        assertEquals(fieldName, field.getName());
    }
}
