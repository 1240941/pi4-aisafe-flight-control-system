package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DecommissionFleetAircraftControllerTest {

    @Test
    void decommissionDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DecommissionFleetAircraftService service = mock(DecommissionFleetAircraftService.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc@aisafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final DecommissionFleetAircraftController controller = new DecommissionFleetAircraftController(authz, service);
        controller.decommissionAircraft("CS-TST");

        verify(service).decommissionMyCompanyAircraft("atcc@aisafe.com", "CS-TST");
    }

    @Test
    void decommissionRequiresAuthorization() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DecommissionFleetAircraftService service = mock(DecommissionFleetAircraftService.class);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final DecommissionFleetAircraftController controller = new DecommissionFleetAircraftController(authz, service);
        assertThrows(IllegalStateException.class, () -> controller.decommissionAircraft("CS-TST"));
    }

    @Test
    void decommissionRequiresSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DecommissionFleetAircraftService service = mock(DecommissionFleetAircraftService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final DecommissionFleetAircraftController controller = new DecommissionFleetAircraftController(authz, service);
        assertThrows(IllegalStateException.class, () -> controller.decommissionAircraft("CS-TST"));
    }
}
