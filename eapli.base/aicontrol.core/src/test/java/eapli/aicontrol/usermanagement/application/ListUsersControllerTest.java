package eapli.aicontrol.usermanagement.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeAll;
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

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;

class ListUsersControllerTest {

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
    @DisplayName("controller enforces expected role check and delegates listing")
    void allUsersEnforcesRoleAndDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final ListUsersController controller = new ListUsersController();

        final SystemUser sampleUser = UserBuilderHelper.builder()
                .withUsername("admin")
                .withPassword("Password1")
                .withName("Admin", "User")
                .withEmail("admin@aicontrol.local")
                .withRoles(AiControlRoles.ADMIN, AiControlRoles.BACKOFFICE_OPERATOR)
                .build();
        final List<SystemUser> expected = List.of(sampleUser);

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.allUsers()).thenReturn(expected);

        final Iterable<SystemUser> users = controller.allUsers();

        assertTrue(users.iterator().hasNext());
        assertEquals(expected, users);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).allUsers();
    }

    @Test
    @DisplayName("controller maps users to read model with status")
    void allUsersViewMapsSystemUsersIntoBackofficeUserView() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final ListUsersController controller = new ListUsersController();

        final SystemUser enabled = mock(SystemUser.class, RETURNS_DEEP_STUBS);
        final SystemUser disabled = mock(SystemUser.class, RETURNS_DEEP_STUBS);

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(enabled.username().toString()).thenReturn("operator");
        when(enabled.email().toString()).thenReturn("operator@aicontrol.local");
        when(enabled.name().firstName()).thenReturn("Backoffice");
        when(enabled.name().lastName()).thenReturn("Operator");
        when(enabled.isActive()).thenReturn(true);
        when(disabled.username().toString()).thenReturn("disabled");
        when(disabled.email().toString()).thenReturn("disabled@aicontrol.local");
        when(disabled.name().firstName()).thenReturn("Disabled");
        when(disabled.name().lastName()).thenReturn("User");
        when(disabled.isActive()).thenReturn(false);
        when(userSvc.allUsers()).thenReturn(List.of(enabled, disabled));

        final List<BackofficeUserView> views = (List<BackofficeUserView>) controller.allUsersView();

        assertEquals(2, views.size());
        assertEquals("operator", views.getFirst().username());
        assertEquals("Enabled", views.getFirst().status());
        assertEquals("Disabled", views.get(1).status());
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).allUsers();
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
