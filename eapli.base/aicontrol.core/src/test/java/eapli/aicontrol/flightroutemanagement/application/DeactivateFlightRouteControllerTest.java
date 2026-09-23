package eapli.aicontrol.flightroutemanagement.application;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.testsupport.PersistenceContextTestSupport;
import eapli.aicontrol.testsupport.StubRepositoryFactory;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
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

    @BeforeAll
    static void configureAuthzRegistryForControllerInstantiation() {
        final UserRepository repoProxy = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[] { UserRepository.class },
                (proxy, method, args) -> {
                    final String name = method.getName();
                    if ("findAll".equals(name) || "allUsers".equals(name) || "activeUsers".equals(name)) {
                        return List.of();
                    }
                    if ("ofIdentity".equals(name) && args != null && args.length == 1 && args[0] instanceof Username) {
                        return Optional.empty();
                    }
                    if ("newTransactionalContext".equals(name) || "buildTransactionalContext".equals(name)) {
                        return mock(TransactionalContext.class);
                    }
                    if (method.getReturnType().equals(Optional.class)) {
                        return Optional.empty();
                    }
                    if (method.getReturnType().equals(boolean.class)) {
                        return false;
                    }
                    if (method.getReturnType().equals(List.class)) {
                        return List.of();
                    }
                    return null;
                });

        AuthzRegistry.configure(repoProxy, new AiControlPasswordPolicy(), new PlainTextEncoder());
    }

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
                .withEmail("atcc.aisafe@aisafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final FlightRoute saved = new FlightRoute("AI101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ");
        when(service.deactivateRouteForMyCompany("AI101", LocalDate.of(2026, 9, 1), "atcc.aisafe@aisafe.com"))
                .thenReturn(saved);

        final DeactivateFlightRouteController controller =
                new DeactivateFlightRouteController(authz, service, auditLog);
        final FlightRoute result = controller.deactivateRoute("AI101", LocalDate.of(2026, 9, 1));

        assertSame(saved, result);
        verify(auditLog).logRemoteRequest("atcc.aisafe@aisafe.com", "deactivateFlightRoute",
                "route=AI101, effectiveFrom=2026-09-01");
    }

    @Test
    void deactivateFailsWhenNotAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        doThrow(new IllegalStateException("forbidden")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        final DeactivateFlightRouteController controller = new DeactivateFlightRouteController(
                authz, mock(DeactivateFlightRouteService.class), mock(RemoteAccessAuditLog.class));
        assertThrows(IllegalStateException.class,
                () -> controller.deactivateRoute("AI101", LocalDate.of(2026, 9, 1)));
    }

    @Test
    void deactivateFailsWhenSessionMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());
        final DeactivateFlightRouteController controller = new DeactivateFlightRouteController(
                authz, mock(DeactivateFlightRouteService.class), mock(RemoteAccessAuditLog.class));
        assertThrows(IllegalStateException.class,
                () -> controller.deactivateRoute("AI101", LocalDate.of(2026, 9, 1)));
    }

    @Test
    void defaultConstructorWiresDependenciesWhenFactoryAvailable() {
        PersistenceContextTestSupport.install(new StubRepositoryFactory(
                mock(), mock(), mock(), mock()));
        assertDoesNotThrow(() -> new DeactivateFlightRouteController());
    }
}
