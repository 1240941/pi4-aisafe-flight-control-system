package eapli.aicontrol.enginemodelmanagement.application;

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
import org.junit.jupiter.api.DisplayName;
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

class RegisterEngineModelControllerTest {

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
    @DisplayName("register engine model enforces backoffice role and delegates to service")
    void registerEngineModelDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final EngineModelRepository repo = mock(EngineModelRepository.class);
        final RegisterEngineModelController controller = new RegisterEngineModelController(repo);

        setField(controller, "authz", authz);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        when(repo.existsByNameAndManufacturer("CFM56-7B", "CFM International")).thenReturn(false);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        final var result = controller.registerEngineModel(
                "CFM56-7B", "CFM International", EngineType.TURBOFAN, 121.4, "Jet A-1", 0.86);

        assertNotNull(result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    @DisplayName("register engine model requires backoffice role")
    void registerEngineModelRequiresBackofficeAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final EngineModelRepository repo = mock(EngineModelRepository.class);
        final RegisterEngineModelController controller = new RegisterEngineModelController(repo);

        setField(controller, "authz", authz);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class, () -> controller.registerEngineModel(
                "GE90-115B", "GE Aerospace", EngineType.TURBOFAN, 513.0, "Jet A-1", 0.89));
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
