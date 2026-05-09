package eapli.aicontrol.aircraftmodelmanagement.application;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.enginemodelmanagement.repositories.EngineModelRepository;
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

class AddCertifiedEngineControllerTest {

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

    @Test
    void addCertifiedEngineRequiresBackofficeRole() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineController controller = new AddCertifiedEngineController(aircraftRepo, engineRepo);

        setField(controller, "authz", authz);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class,
                () -> controller.addCertifiedEngine("A320-200", "Airbus", "CFM56-5B", "CFM International"));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    void addCertifiedEngineWhenAuthorizedDelegatesToServiceFlow() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineController controller = new AddCertifiedEngineController(aircraftRepo, engineRepo);

        setField(controller, "authz", authz);

        final AircraftModel model = new AircraftModel("A320-200", "Airbus", AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
        final EngineModel engine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);
        when(aircraftRepo.findByNameAndManufacturer("A320-200", "Airbus")).thenReturn(Optional.of(model));
        when(engineRepo.findByNameAndManufacturer("CFM56-5B", "CFM International"))
                .thenReturn(Optional.of(engine));

        controller.addCertifiedEngine("A320-200", "Airbus", "CFM56-5B", "CFM International");

        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        verify(aircraftRepo).save(model);
    }

    @Test
    void legacyTwoArgApiWhenAuthorizedDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final AddCertifiedEngineController controller = new AddCertifiedEngineController(aircraftRepo, engineRepo);

        setField(controller, "authz", authz);

        final AircraftModel model = new AircraftModel("A320-200", "Airbus", AircraftType.PASSENGER,
                180, 10_000, 5_000, 20_000, 80_000, 70_000,
                0.35, 0.02, 120, 12_000, 800,
                List.of());
        final EngineModel engine = new EngineModel("CFM56-5B", "CFM International", EngineType.TURBOFAN,
                120.0, "Jet A-1", 0.85);
        when(aircraftRepo.ofIdentity("A320-200")).thenReturn(Optional.of(model));
        when(engineRepo.findAll()).thenReturn(List.of(engine));

        controller.addCertifiedEngine("A320-200", "CFM56-5B");

        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        verify(aircraftRepo).save(model);
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
