package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CreateFlightRouteControllerTest {

    @Test
    void createDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final CreateFlightRouteService service = mock(CreateFlightRouteService.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc.aisafe@aisafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final FlightRoute saved = new FlightRoute("AI101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ");
        when(service.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc.aisafe@aisafe.com"))
                .thenReturn(saved);

        final CreateFlightRouteController controller = new CreateFlightRouteController(authz, service);
        final FlightRoute result = controller.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ");

        assertSame(saved, result);
        verify(service).createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ", "atcc.aisafe@aisafe.com");
    }

    @Test
    void createFailsWhenNotAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final CreateFlightRouteService service = mock(CreateFlightRouteService.class);
        doThrow(new IllegalStateException("forbidden")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final CreateFlightRouteController controller = new CreateFlightRouteController(authz, service);

        assertThrows(IllegalStateException.class,
                () -> controller.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ"));
    }

    @Test
    void constructorRejectsNullAuthz() {
        assertThrows(NullPointerException.class,
                () -> new CreateFlightRouteController(null, mock(CreateFlightRouteService.class)));
    }

    @Test
    void constructorRejectsNullService() {
        assertThrows(NullPointerException.class,
                () -> new CreateFlightRouteController(mock(AuthorizationService.class), null));
    }

    @Test
    void createFailsWhenSessionMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final CreateFlightRouteService service = mock(CreateFlightRouteService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final CreateFlightRouteController controller = new CreateFlightRouteController(authz, service);

        assertThrows(IllegalStateException.class,
                () -> controller.createFlightRoute("AI101", "OPO", "LPPR", "VSE", "LPVZ"));
    }
}
