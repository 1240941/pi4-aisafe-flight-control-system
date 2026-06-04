package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.testsupport.PersistenceContextTestSupport;
import eapli.aicontrol.testsupport.StubRepositoryFactory;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeactivateFlightRouteControllerTest {

    @AfterEach
    void restorePersistenceContext() {
        PersistenceContextTestSupport.restore();
    }

    @Test
    void deactivateDelegatesWhenAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DeactivateFlightRouteService service = mock(DeactivateFlightRouteService.class);
        final RemoteAccessAuditLog auditLog = mock(RemoteAccessAuditLog.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc.alsafe@alsafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final FlightRoute saved = new FlightRoute("AL101", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ");
        when(service.deactivateRouteForMyCompany("AL101", LocalDate.of(2026, 9, 1), "atcc.alsafe@alsafe.com"))
                .thenReturn(saved);

        final DeactivateFlightRouteController controller =
                new DeactivateFlightRouteController(authz, service, auditLog);
        final FlightRoute result = controller.deactivateRoute("AL101", LocalDate.of(2026, 9, 1));

        assertSame(saved, result);
        verify(auditLog).logRemoteRequest("atcc.alsafe@alsafe.com", "deactivateFlightRoute",
                "route=AL101, effectiveFrom=2026-09-01");
    }

    @Test
    void deactivateFailsWhenNotAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        doThrow(new IllegalStateException("forbidden")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        final DeactivateFlightRouteController controller = new DeactivateFlightRouteController(
                authz, mock(DeactivateFlightRouteService.class), mock(RemoteAccessAuditLog.class));
        assertThrows(IllegalStateException.class,
                () -> controller.deactivateRoute("AL101", LocalDate.of(2026, 9, 1)));
    }

    @Test
    void deactivateFailsWhenSessionMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());
        final DeactivateFlightRouteController controller = new DeactivateFlightRouteController(
                authz, mock(DeactivateFlightRouteService.class), mock(RemoteAccessAuditLog.class));
        assertThrows(IllegalStateException.class,
                () -> controller.deactivateRoute("AL101", LocalDate.of(2026, 9, 1)));
    }

    @Test
    void defaultConstructorWiresDependenciesWhenFactoryAvailable() {
        PersistenceContextTestSupport.install(new StubRepositoryFactory(
                mock(), mock(), mock(), mock()));
        assertDoesNotThrow(() -> new DeactivateFlightRouteController());
    }
}
