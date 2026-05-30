package eapli.aicontrol.flightroutemanagement.domain;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteEmbeddablesOrmTest {

    @Test
    void flightRouteIsJpaEntityWithEmbeddedComponents() throws Exception {
        assertTrue(FlightRoute.class.isAnnotationPresent(Entity.class));

        assertEmbedded(FlightRoute.class, "companyName");
        assertEmbedded(FlightRoute.class, "departureAirport");
        assertEmbedded(FlightRoute.class, "arrivalAirport");

        assertTrue(RouteName.class.isAnnotationPresent(Embeddable.class));
        assertTrue(RouteAirportCodes.class.isAnnotationPresent(Embeddable.class));
    }

    private static void assertEmbedded(final Class<?> type, final String fieldName) throws Exception {
        final Field field = type.getDeclaredField(fieldName);
        assertNotNull(field.getAnnotation(Embedded.class));
    }
}
