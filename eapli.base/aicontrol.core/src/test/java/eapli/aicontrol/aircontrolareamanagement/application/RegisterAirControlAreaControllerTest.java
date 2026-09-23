package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegisterAirControlAreaControllerTest {

    @Test
    void registerAirControlAreaRequiresBackofficeRole() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        final RegisterAirControlAreaController controller =
                new RegisterAirControlAreaController(authz, repo);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class,
                () -> controller.registerAirControlArea(
                        "TST01",
                        500.0,
                        10.0, 20.0,
                        30.0, 40.0));

        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    void registerAirControlAreaWhenAuthorizedDelegatesToService() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        final RegisterAirControlAreaController controller =
                new RegisterAirControlAreaController(authz, repo);

        // ✅ FIX: prevent real void execution
        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        final AirControlArea area = mock(AirControlArea.class);
        when(repo.save(any())).thenReturn(area);

        controller.registerAirControlArea(
                "TST01",
                500.0,
                10.0, 20.0,
                30.0, 40.0);

        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        verify(repo).save(any(AirControlArea.class));
    }

    @Test
    void registerAirControlAreaFailsWithInvalidInputs() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        final RegisterAirControlAreaController controller =
                new RegisterAirControlAreaController(authz, repo);

        // ⚠️ not strictly needed since auth is not reached in validation failures,
        // but safe if controller checks auth first
        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        // Blank area code
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("   ", 500.0, 10, 20, 30, 40));

        // Negative fuel
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST02", -100, 10, 20, 30, 40));

        // Latitude out of bounds
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST03", 100, 100, 20, 30, 40));

        // Longitude out of bounds
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST04", 100, 10, 20, 30, 200));

        // Zero latitude range: SW.lat == NE.lat
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST05", 100, 10, 20, 10, 40));

        // Zero longitude range: SW.lon == NE.lon
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST06", 100, 10, 20, 30, 20));

        // Inverted corner order: NE south of SW
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST07", 100, 40, 20, 10, 30));

        // Inverted corner order: NE west of SW
        assertThrows(IllegalArgumentException.class,
                () -> controller.registerAirControlArea("TST08", 100, 10, 40, 30, 20));
    }
}