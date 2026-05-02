package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.airportmanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterAirportControllerTest {
    @BeforeAll
    static void configureAuthzRegistryForControllerInstantiation() {
        final UserRepository repoProxy = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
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

    @Test
    void registerAirportDelegatesWithBackofficeAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportController controller = new RegisterAirportController(airportRepository, areaRepository);

        setField(controller, "authz", authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        when(airportRepository.existsByIataCode("OPO")).thenReturn(false);
        when(airportRepository.existsByIcaoCode("LPPR")).thenReturn(false);
        when(areaRepository.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 40.0, -9.0, 42.0, -7.0)));
        when(airportRepository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(inv -> inv.getArgument(0));

        final var result = controller.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", 41.1579, -8.6291, 69.0, "PT_NORTH", "PT");

        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    void registerAirportRequiresBackofficeAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportController controller = new RegisterAirportController(airportRepository, areaRepository);

        setField(controller, "authz", authz);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class, () -> controller.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", 41.1579, -8.6291, 69.0, "PT_NORTH", "PT"));
    }

    @Test
    void registerAirportRejectsInvalidCoordinatesInController() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirportRepository airportRepository = mock(AirportRepository.class);
        final AirControlAreaRepository areaRepository = mock(AirControlAreaRepository.class);
        final RegisterAirportController controller = new RegisterAirportController(airportRepository, areaRepository);

        setField(controller, "authz", authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalArgumentException.class, () -> controller.registerAirport(
                "Porto Airport", "Maia", "OPO", "LPPR", 91.0, -8.6291, 69.0, "PT_NORTH", "PT"));
    }

    @Test
    void defaultConstructorCanBeCreated() {
        assertDoesNotThrow(() -> {
            new RegisterAirportController();
        });
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
