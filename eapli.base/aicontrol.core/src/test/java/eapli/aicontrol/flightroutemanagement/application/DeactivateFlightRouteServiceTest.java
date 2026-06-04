package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.DomainClock;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeactivateFlightRouteServiceTest {

    private static final String ROUTE = "AL101";
    private static final String COMPANY = "ALSafe";
    private static final String EMAIL = "atcc@alsafe.com";

    private FlightRouteRepository routeRepo;
    private FlightPlanRepository flightPlanRepo;
    private DomainUserRepository userRepo;
    private DeactivateFlightRouteService service;

    @BeforeEach
    void setUp() {
        DomainClock.setClock(Clock.fixed(LocalDate.of(2026, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
        routeRepo = mock(FlightRouteRepository.class);
        flightPlanRepo = mock(FlightPlanRepository.class);
        userRepo = mock(DomainUserRepository.class);
        service = new DeactivateFlightRouteService(routeRepo, flightPlanRepo, userRepo);
    }

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    void schedulesDeactivationForOwnCompanyRoute() {
        final FlightRoute route = new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ");
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(route));
        when(flightPlanRepo.existsRegisteredDepartureStrictlyAfter(ROUTE, LocalDate.of(2026, 9, 1))).thenReturn(false);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        final FlightRoute result = service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL);

        assertEquals(RouteStatus.DEACTIVATION_SCHEDULED, result.status());
        assertEquals(LocalDate.of(2026, 9, 1), result.deactivationEffectiveDate().orElseThrow());
    }

    @Test
    void rejectsWithoutSecurityClearance() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(false);
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void rejectsWhenRouteNotFound() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
    }

    @Test
    void rejectsWhenRouteBelongsToOtherCompany() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        when(routeRepo.findByRouteName("OT101")).thenReturn(Optional.of(
                new FlightRoute("OT101", "OtherCo", "OPO", "LPPR", "VSE", "LPVZ")));
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany("OT101", LocalDate.of(2026, 9, 1), EMAIL));
    }

    @Test
    void rejectsWhenPlannedFlightsExistAfterDate() {
        final FlightRoute route = new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ");
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(route));
        when(flightPlanRepo.existsRegisteredDepartureStrictlyAfter(ROUTE, LocalDate.of(2026, 9, 1))).thenReturn(true);
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void rejectsNullEffectiveDate() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, null, EMAIL));
    }

    @Test
    void rejectsBlankEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), "  "));
    }

    @Test
    void rejectsWithoutCompanyScope() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class,
                () -> service.deactivateRouteForMyCompany(ROUTE, LocalDate.of(2026, 9, 1), EMAIL));
    }

    @Test
    void rejectsBlankRouteName() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        assertThrows(IllegalArgumentException.class,
                () -> service.deactivateRouteForMyCompany("  ", LocalDate.of(2026, 9, 1), EMAIL));
    }

    @Test
    void normalizesRouteNameToUpperCase() {
        final FlightRoute route = new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ");
        when(userRepo.hasValidSecurityClearanceForUserEmail(EMAIL)).thenReturn(true);
        when(userRepo.airTransportCompanyNameForUserEmail(EMAIL)).thenReturn(Optional.of(COMPANY));
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(route));
        when(flightPlanRepo.existsRegisteredDepartureStrictlyAfter(ROUTE, LocalDate.of(2026, 9, 1))).thenReturn(false);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        service.deactivateRouteForMyCompany("al101", LocalDate.of(2026, 9, 1), EMAIL);

        verify(routeRepo).findByRouteName(ROUTE);
    }
}
