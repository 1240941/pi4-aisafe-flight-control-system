package eapli.aicontrol.flightroutemanagement.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightRouteTest {

    @Test
    void createsActiveRouteWhenValid() {
        final FlightRoute route = new FlightRoute("al101", "ALSafe",
                "opo", "lppr", "vse", "lpvz");
        assertEquals("AL101", route.routeName());
        assertEquals("ALSafe", route.companyName());
        assertEquals("OPO", route.departureIata());
        assertEquals("LPPR", route.departureIcao());
        assertEquals("VSE", route.arrivalIata());
        assertEquals("LPVZ", route.arrivalIcao());
        assertEquals(RouteStatus.ACTIVE, route.status());
    }

    @Test
    void rejectsDuplicateAirports() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("AL102", "ALSafe", "OPO", "LPPR", "OPO", "LPPR"));
    }

    @Test
    void allowsSameIataWithDifferentIcao() {
        final FlightRoute route = new FlightRoute("AL103", "ALSafe", "OPO", "LPPR", "OPO", "XXXX");
        assertEquals("OPO", route.departureIata());
        assertEquals("OPO", route.arrivalIata());
        assertNotEquals(route.departureIcao(), route.arrivalIcao());
    }

    @Test
    void rejectsInvalidRouteNameFormat() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("A1", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("AL12345", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("ALPH", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
    }

    @Test
    void rejectsRouteNameNotMatchingCompanyInitials() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("TP101", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
    }

    @Test
    void rejectsBlankOrNullMandatoryFields() {
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute(null, "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("AL101", "  ", "OPO", "LPPR", "VSE", "LPVZ"));
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("AL101", "ALSafe", "OP", "LPPR", "VSE", "LPVZ"));
        assertThrows(IllegalArgumentException.class,
                () -> new FlightRoute("AL101", "ALSafe", "OPO", "LPR", "VSE", "LPVZ"));
    }

    @Test
    void equalsAndHashCodeByRouteName() {
        final FlightRoute first = new FlightRoute("AL101", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        final FlightRoute sameName = new FlightRoute("AL101", "ALSafe", "LIS", "LPPT", "OPO", "LPPR");
        final FlightRoute other = new FlightRoute("AL102", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");

        assertEquals(first, first);
        assertEquals(first, sameName);
        assertEquals(first.hashCode(), sameName.hashCode());
        assertNotEquals(first, other);
        assertNotEquals(null, first);
        assertNotEquals("AL101", first);
    }

    @Test
    void validateCanBeCalledExplicitly() {
        final FlightRoute route = new FlightRoute("AL104", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        route.validate();
        assertEquals(RouteStatus.ACTIVE, route.status());
    }

    @Test
    void reconstitutesWithExplicitStatus() {
        final FlightRoute route = new FlightRoute("AL107", "ALSafe",
                "OPO", "LPPR", "VSE", "LPVZ", RouteStatus.SUSPENDED);
        assertEquals(RouteStatus.SUSPENDED, route.status());
        assertEquals("AL107", route.routeName());
    }

    @Test
    void sevenArgConstructorRejectsNullStatus() {
        assertThrows(NullPointerException.class,
                () -> new FlightRoute("AL108", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ", null));
    }

    @Test
    void validateRejectsNullCompanyNameViaReflection() throws Exception {
        final FlightRoute route = new FlightRoute("AL109", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        final var field = FlightRoute.class.getDeclaredField("companyName");
        field.setAccessible(true);
        field.set(route, null);
        assertThrows(IllegalArgumentException.class, route::validate);
    }

    @Test
    void validateRejectsInvalidRouteNamePatternViaReflection() throws Exception {
        final FlightRoute route = new FlightRoute("AL110", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        final var field = FlightRoute.class.getDeclaredField("routeName");
        field.setAccessible(true);
        field.set(route, new RouteName("BADNAME"));
        assertThrows(IllegalArgumentException.class, route::validate);
    }

    @Test
    void validateRejectsNullRouteNameViaReflection() throws Exception {
        final FlightRoute route = new FlightRoute("AL105", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        final var field = FlightRoute.class.getDeclaredField("routeName");
        field.setAccessible(true);
        field.set(route, null);
        assertThrows(IllegalStateException.class, route::validate);
    }

    @Test
    void validateRejectsNullStatusViaReflection() throws Exception {
        final FlightRoute route = new FlightRoute("AL106", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        final var field = FlightRoute.class.getDeclaredField("status");
        field.setAccessible(true);
        field.set(route, null);
        assertThrows(IllegalStateException.class, route::validate);
    }

    @Test
    void protectedConstructorForOrm() throws Exception {
        final var ctor = FlightRoute.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }

    @Test
    void scheduleDeactivationSetsStatusAndDate() {
        eapli.aicontrol.usermanagement.domain.DomainClock.setClock(
                java.time.Clock.fixed(java.time.LocalDate.of(2026, 6, 1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant(),
                        java.time.ZoneOffset.UTC));
        try {
            final FlightRoute route = new FlightRoute("AL107", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
            route.scheduleDeactivation(java.time.LocalDate.of(2026, 7, 1));
            assertEquals(RouteStatus.DEACTIVATION_SCHEDULED, route.status());
            assertEquals(java.time.LocalDate.of(2026, 7, 1), route.deactivationEffectiveDate().orElseThrow());
        } finally {
            eapli.aicontrol.usermanagement.domain.DomainClock.reset();
        }
    }

    @Test
    void isAvailableForDepartureOnHonoursDeactivationSchedule() {
        final FlightRoute route = new FlightRoute("AL110", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ",
                RouteStatus.DEACTIVATION_SCHEDULED, java.time.LocalDate.of(2026, 8, 1));
        assertTrue(route.isAvailableForDepartureOn(java.time.LocalDate.of(2026, 7, 31)));
        assertFalse(route.isAvailableForDepartureOn(java.time.LocalDate.of(2026, 8, 1)));
    }

    @Test
    void scheduleDeactivationRejectsPastOrTodayDate() {
        eapli.aicontrol.usermanagement.domain.DomainClock.setClock(
                java.time.Clock.fixed(java.time.LocalDate.of(2026, 6, 1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant(),
                        java.time.ZoneOffset.UTC));
        try {
            final FlightRoute route = new FlightRoute("AL111", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
            assertThrows(IllegalArgumentException.class, () -> route.scheduleDeactivation(java.time.LocalDate.of(2026, 6, 1)));
            assertThrows(IllegalArgumentException.class, () -> route.scheduleDeactivation(java.time.LocalDate.of(2026, 5, 1)));
        } finally {
            eapli.aicontrol.usermanagement.domain.DomainClock.reset();
        }
    }

    @Test
    void scheduleDeactivationRejectsNonActiveRoute() {
        eapli.aicontrol.usermanagement.domain.DomainClock.setClock(
                java.time.Clock.fixed(java.time.LocalDate.of(2026, 6, 1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant(),
                        java.time.ZoneOffset.UTC));
        try {
            final FlightRoute route = new FlightRoute("AL112", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ", RouteStatus.SUSPENDED);
            assertThrows(IllegalArgumentException.class, () -> route.scheduleDeactivation(java.time.LocalDate.of(2026, 7, 1)));
        } finally {
            eapli.aicontrol.usermanagement.domain.DomainClock.reset();
        }
    }

    @Test
    void isAvailableForDepartureOnRejectsSuspendedAndNullDate() {
        final FlightRoute suspended = new FlightRoute("AL113", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ", RouteStatus.SUSPENDED);
        assertFalse(suspended.isAvailableForDepartureOn(java.time.LocalDate.of(2026, 7, 1)));
        final FlightRoute active = new FlightRoute("AL114", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        assertTrue(active.isAvailableForDepartureOn(java.time.LocalDate.of(2026, 7, 1)));
        assertThrows(IllegalArgumentException.class, () -> active.isAvailableForDepartureOn(null));
    }

    @Test
    void reconstitutedScheduledRouteRequiresEffectiveDate() {
        assertThrows(IllegalStateException.class, () ->
                new FlightRoute("AL115", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ",
                        RouteStatus.DEACTIVATION_SCHEDULED, null));
    }
}
