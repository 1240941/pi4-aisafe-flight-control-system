package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterAirportControllerTest {

    // ------------------------
    // AUTH HELPERS (safe stubs)
    // ------------------------

    private AuthorizationService mockAuthSuccess() {
        AuthorizationService authz = mock(AuthorizationService.class);
        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());
        return authz;
    }

    private AuthorizationService mockAuthFail() {
        AuthorizationService authz = mock(AuthorizationService.class);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());
        return authz;
    }

    // ------------------------
    // TESTS
    // ------------------------

    @Test
    void registerAirportRequiresBackofficeRole() {

        final AuthorizationService authz = mockAuthFail();
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        final RegisterAirportController controller =
                new RegisterAirportController(authz, airportRepo, areaRepo);

        assertThrows(
                IllegalStateException.class,
                () -> controller.registerAirport(
                        "Porto Airport",
                        "Maia",
                        "OPO",
                        "LPPR",
                        41.242,
                        -8.678,
                        69.0,
                        "PT_NORTH"
                )
        );

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
    }

    @Test
    void registerAirportDelegatesToServiceWhenAuthorized() {

        final AuthorizationService authz = mockAuthSuccess();
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        final RegisterAirportController controller =
                new RegisterAirportController(authz, airportRepo, areaRepo);

        AirControlArea area = new AirControlArea(
                "PT_NORTH",
                40.0,
                -9.0,
                42.0,
                -7.0,
                1000.0
        );

        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(area));

        controller.registerAirport(
                "Porto Airport",
                "Maia",
                "OPO",
                "LPPR",
                41.242,
                -8.678,
                69.0,
                "PT_NORTH"
        );

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verify(airportRepo).save(any(Airport.class));
    }

    @Test
    void registerAirportThrowsWhenAirControlAreaNotFound() {

        final AuthorizationService authz = mockAuthSuccess();
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        final RegisterAirportController controller =
                new RegisterAirportController(authz, airportRepo, areaRepo);

        when(areaRepo.findByAreaCode("UNKNOWN_AREA"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.registerAirport(
                        "Lisbon Airport",
                        "Lisbon",
                        "LIS",
                        "LPPT",
                        38.774,
                        -9.134,
                        112.0,
                        "UNKNOWN_AREA"
                )
        );

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verify(airportRepo, never()).save(any());
    }

    @Test
    void registerAirportRejectsInvalidLatitudeLongitude() {

        final AuthorizationService authz = mockAuthSuccess();
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        final RegisterAirportController controller =
                new RegisterAirportController(authz, airportRepo, areaRepo);

        AirControlArea area = new AirControlArea(
                "PT_SOUTH",
                36.0,
                -9.0,
                38.0,
                -7.0,
                1000.0
        );

        when(areaRepo.findByAreaCode("PT_SOUTH"))
                .thenReturn(Optional.of(area));

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.registerAirport(
                        "Invalid Airport",
                        "Nowhere",
                        "INV",
                        "XXXX",
                        50.0,
                        -8.0,
                        100.0,
                        "PT_SOUTH"
                )
        );

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verify(airportRepo, never()).save(any());
    }

    @Test
    void registerAirportSavesMultipleAirportsCorrectly() {

        final AuthorizationService authz = mockAuthSuccess();
        final AirportRepository airportRepo = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        final RegisterAirportController controller =
                new RegisterAirportController(authz, airportRepo, areaRepo);

        AirControlArea area = new AirControlArea(
                "PT_CENTER",
                39.0,
                -9.0,
                41.0,
                -7.0,
                1000.0
        );

        when(areaRepo.findByAreaCode("PT_CENTER"))
                .thenReturn(Optional.of(area));

        controller.registerAirport("Airport1", "City1", "A01", "C1P1",
                40.0, -8.0, 50.0, "PT_CENTER");

        controller.registerAirport("Airport2", "City2", "A02", "C2P2",
                40.5, -8.5, 70.0, "PT_CENTER");

        verify(authz, times(2))
                .ensureAuthenticatedUserHasAnyOf(any());

        verify(airportRepo, times(2)).save(any());
    }
}