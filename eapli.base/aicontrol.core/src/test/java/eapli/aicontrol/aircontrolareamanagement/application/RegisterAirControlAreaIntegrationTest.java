package eapli.aicontrol.aircontrolareamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * End-to-end checks across {@link RegisterAirControlAreaController},
 * {@link RegisterAirControlAreaService} and {@link AirControlArea} without
 * mocking the saved aggregate. Guards against a previous defect where the
 * service signature was {@code (minLat, maxLat, minLon, maxLon)} while the
 * controller passed {@code (lat1, lon1, lat2, lon2)}, silently permuting
 * the coordinates.
 */
class RegisterAirControlAreaIntegrationTest {

    @Test
    void coordinatesArePersistedExactlyAsProvided() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        when(repo.existsByAreaCode("PT_NORTH")).thenReturn(false);
        when(repo.save(any(AirControlArea.class))).thenAnswer(inv -> inv.getArgument(0));

        final RegisterAirControlAreaController controller =
                new RegisterAirControlAreaController(authz, repo);

        // PT_NORTH: SW = (40, -9), NE = (42, -7)
        controller.registerAirControlArea(
                "PT_NORTH",
                100.0,
                40.0, -9.0,
                42.0, -7.0);

        final ArgumentCaptor<AirControlArea> captor = ArgumentCaptor.forClass(AirControlArea.class);
        verify(repo).save(captor.capture());

        final AirControlArea saved = captor.getValue();
        assertEquals("PT_NORTH", saved.areaCode());
        assertEquals(40.0, saved.minLatitude(), 1e-9, "SW.lat must be persisted as minLatitude");
        assertEquals(-9.0, saved.minLongitude(), 1e-9, "SW.lon must be persisted as minLongitude");
        assertEquals(42.0, saved.maxLatitude(), 1e-9, "NE.lat must be persisted as maxLatitude");
        assertEquals(-7.0, saved.maxLongitude(), 1e-9, "NE.lon must be persisted as maxLongitude");
        assertEquals(100.0, saved.minFuelAtArrival(), 1e-9);
    }

    @Test
    void invertedCornersAreRejectedAtTheControllerBoundary() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository repo = mock(AirControlAreaRepository.class);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        when(repo.existsByAreaCode("BAD")).thenReturn(false);

        final RegisterAirControlAreaController controller =
                new RegisterAirControlAreaController(authz, repo);

        // SW=(42, -7), NE=(40, -9): NE is south-west of SW — must fail.
        assertThrows(IllegalArgumentException.class, () ->
                controller.registerAirControlArea(
                        "BAD",
                        100.0,
                        42.0, -7.0,
                        40.0, -9.0));
    }
}
