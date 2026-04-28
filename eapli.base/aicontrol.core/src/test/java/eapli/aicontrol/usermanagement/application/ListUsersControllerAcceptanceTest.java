package eapli.aicontrol.usermanagement.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

/**
 * Acceptance test-first specification for listing users.
 * Enable these tests when implementation starts.
 */
@Disabled("List users with status is not implemented yet - enable after implementation")
class ListUsersControllerAcceptanceTest {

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
    @DisplayName("admin can list users including enabled and disabled")
    void adminCanListUsersIncludingEnabledAndDisabled() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final ListUsersController controller = new ListUsersController();

        final SystemUser enabledUser = UserBuilderHelper.builder()
                .withUsername("enabled")
                .withPassword("Password1")
                .withName("Enabled", "User")
                .withEmail("enabled@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        final SystemUser disabledUser = UserBuilderHelper.builder()
                .withUsername("disabled")
                .withPassword("Password1")
                .withName("Disabled", "User")
                .withEmail("disabled@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.allUsers()).thenReturn(List.of(enabledUser, disabledUser));

        final Iterable<SystemUser> result = controller.allUsers();

        assertEquals(2, ((List<SystemUser>) result).size());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).allUsers();
    }

    @Test
    @DisplayName("non-admin cannot execute list users")
    void nonAdminCannotListUsers() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final ListUsersController controller = new ListUsersController();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalStateException.class, controller::allUsers);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
