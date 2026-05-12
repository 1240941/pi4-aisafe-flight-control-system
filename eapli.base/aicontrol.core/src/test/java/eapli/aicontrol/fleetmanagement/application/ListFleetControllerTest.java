package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListFleetControllerTest {

    @Test
    void listFleetDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListFleetService service = mock(ListFleetService.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc@alsafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();

        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);

        final FleetAircraft row = new FleetAircraft("CS-1", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.now(), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0);
        when(service.listMyFleet("atcc@alsafe.com")).thenReturn(List.of(row));

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final ListFleetController controller = new ListFleetController(authz, service);
        assertEquals(1, controller.listFleet().size());
        verify(service).listMyFleet("atcc@alsafe.com");
    }

    @Test
    void listFleetFilteredVariantsDelegate() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListFleetService service = mock(ListFleetService.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc@alsafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();

        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final ListFleetController controller = new ListFleetController(authz, service);

        when(service.listMyFleetByModel("atcc@alsafe.com", "737-800")).thenReturn(List.of());
        when(service.listMyFleetByMaker("atcc@alsafe.com", "Boeing")).thenReturn(List.of());
        when(service.listMyFleetByCapacity("atcc@alsafe.com", 189)).thenReturn(List.of());
        when(service.listMyFleetByAgeYears("atcc@alsafe.com", 5)).thenReturn(List.of());

        controller.listFleetByModel("737-800");
        controller.listFleetByMaker("Boeing");
        controller.listFleetByCapacity(189);
        controller.listFleetByAgeYears(5);

        verify(service).listMyFleetByModel("atcc@alsafe.com", "737-800");
        verify(service).listMyFleetByMaker("atcc@alsafe.com", "Boeing");
        verify(service).listMyFleetByCapacity("atcc@alsafe.com", 189);
        verify(service).listMyFleetByAgeYears("atcc@alsafe.com", 5);
    }

    @Test
    void listFleetRequiresAuthorization() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListFleetService service = mock(ListFleetService.class);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final ListFleetController controller = new ListFleetController(authz, service);
        assertThrows(IllegalStateException.class, controller::listFleet);
    }

    @Test
    void listFleetRequiresSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final ListFleetService service = mock(ListFleetService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final ListFleetController controller = new ListFleetController(authz, service);
        assertThrows(IllegalStateException.class, controller::listFleet);
    }
}
