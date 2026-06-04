package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateFlightRouteServiceTest {

    @Test
    void createSavesWhenValid() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL101")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        final FlightRoute saved = service.createFlightRoute("al101", "opo", "lppr", "vse", "lpvz", "atcc@alsafe.com");

        assertEquals("AL101", saved.routeName());
        verify(routeRepo).existsByRouteName("AL101");
        verify(routeRepo).save(any(FlightRoute.class));
    }

    @Test
    void createFailsWhenRouteNameExists() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL101")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createFailsWhenDepartureAirportMissing() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL101")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createFailsWhenArrivalAirportMissing() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL101")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createFailsWhenCollaboratorHasNoCompanyScope() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("pilot@alsafe.com")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "pilot@alsafe.com"));
        verify(routeRepo, never()).existsByRouteName(any());
    }

    @Test
    void createFailsWhenCollaboratorEmailMissing() {
        final CreateFlightRouteService service = new CreateFlightRouteService(
                mock(FlightRouteRepository.class), mock(AirportRepository.class), mock(DomainUserRepository.class));

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPVZ", "   "));
    }

    @Test
    void createFailsWhenRouteNameMissing() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute(null, "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("  ", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createFailsWhenAirportCodeInvalid() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL101")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OP", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", "OPO", "LPPR", "VSE", "LPV", "atcc@alsafe.com"));
        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL101", null, "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
    }

    @Test
    void createFailsWhenDepartureAndArrivalAreSameAirport() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL102")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("AL102", "OPO", "LPPR", "OPO", "LPPR", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createFailsWhenRouteNameDoesNotMatchCompanyInitials() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("TP101")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.createFlightRoute("TP101", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com"));
        verify(routeRepo, never()).save(any());
    }

    @Test
    void createTrimsCollaboratorEmailBeforeResolvingCompany() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL103")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        service.createFlightRoute("AL103", "OPO", "LPPR", "VSE", "LPVZ", "  atcc@alsafe.com  ");

        verify(users).airTransportCompanyNameForUserEmail("atcc@alsafe.com");
    }

    @Test
    void createNormalizesAirportCodesWithWhitespace() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL105")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        final FlightRoute saved = service.createFlightRoute("AL105", " opo ", " lppr ", " vse ", " lpvz ",
                "atcc@alsafe.com");

        assertEquals("OPO", saved.departureIata());
        assertEquals("LPPR", saved.departureIcao());
        verify(airportRepo).existsByIataCodeAndIcaoCode("OPO", "LPPR");
        verify(airportRepo).existsByIataCodeAndIcaoCode("VSE", "LPVZ");
    }

    @Test
    void createSetsActiveStatusOnNewRoute() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);
        final CreateFlightRouteService service = new CreateFlightRouteService(routeRepo, airportRepo, users);

        when(users.airTransportCompanyNameForUserEmail("atcc@alsafe.com")).thenReturn(Optional.of("ALSafe"));
        when(routeRepo.existsByRouteName("AL104")).thenReturn(false);
        when(airportRepo.existsByIataCodeAndIcaoCode("OPO", "LPPR")).thenReturn(true);
        when(airportRepo.existsByIataCodeAndIcaoCode("VSE", "LPVZ")).thenReturn(true);
        when(routeRepo.save(any(FlightRoute.class))).thenAnswer(inv -> inv.getArgument(0));

        final FlightRoute saved = service.createFlightRoute("AL104", "OPO", "LPPR", "VSE", "LPVZ", "atcc@alsafe.com");

        assertEquals(eapli.aicontrol.flightroutemanagement.domain.RouteStatus.ACTIVE, saved.status());
    }

    @Test
    void constructorRejectsNullRepositories() {
        final FlightRouteRepository routeRepo = mock(FlightRouteRepository.class);
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final DomainUserRepository users = mock(DomainUserRepository.class);

        assertThrows(NullPointerException.class, () -> new CreateFlightRouteService(null, airportRepo, users));
        assertThrows(NullPointerException.class, () -> new CreateFlightRouteService(routeRepo, null, users));
        assertThrows(NullPointerException.class, () -> new CreateFlightRouteService(routeRepo, airportRepo, null));
    }
}
