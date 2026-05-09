package eapli.aicontrol.aircraftmodelmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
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

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterAircraftModelControllerTest {

    private static final List<CertifiedEngineReference> ENGINES = List.of(
            new CertifiedEngineReference("CFM56-7B", "CFM International"));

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
    void registerAircraftModelEnforcesBackofficeRoleAndDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelController controller = new RegisterAircraftModelController(aircraftRepo, engineRepo);

        setField(controller, "authz", authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        final EngineModel engine = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);
        when(aircraftRepo.findByNameAndManufacturer("737", "Boeing")).thenReturn(Optional.empty());
        when(engineRepo.findByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(Optional.of(engine));
        when(aircraftRepo.save(any(AircraftModel.class))).thenAnswer(inv -> inv.getArgument(0));

        final AircraftModel result = controller.registerAircraftModel(
                "737", "Boeing", AircraftType.PASSENGER,
                100, 1.0, 2.0, 3.0, 4.0, 3.5,
                0.1, 0.02, 10.0, 1000.0, 200.0,
                ENGINES);

        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        verify(aircraftRepo).save(any(AircraftModel.class));
    }

    @Test
    void registerAircraftModelRequiresBackofficeAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AircraftModelRepository aircraftRepo = mock(AircraftModelRepository.class);
        final EngineModelRepository engineRepo = mock(EngineModelRepository.class);
        final RegisterAircraftModelController controller = new RegisterAircraftModelController(aircraftRepo, engineRepo);

        setField(controller, "authz", authz);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class, () -> controller.registerAircraftModel(
                "737", "Boeing", AircraftType.PASSENGER,
                100, 1.0, 2.0, 3.0, 4.0, 3.5,
                0.1, 0.02, 10.0, 1000.0, 200.0,
                ENGINES));
    }

    @Test
    void defaultConstructorFailsWithoutPersistenceClasspath() {
        assertThrows(IllegalStateException.class, RegisterAircraftModelController::new);
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
