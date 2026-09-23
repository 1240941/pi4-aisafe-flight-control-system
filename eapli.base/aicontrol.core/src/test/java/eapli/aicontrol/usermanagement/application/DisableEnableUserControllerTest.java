package eapli.aicontrol.usermanagement.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

class DisableEnableUserControllerTest {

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
    @DisplayName("disable user enforces admin role and delegates to service")
    void disableUserDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser user = sampleUser();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.deactivateUser(user)).thenReturn(user);

        final SystemUser result = controller.disableUser(user);

        assertSame(user, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).deactivateUser(user);
    }

    @Test
    @DisplayName("enable user enforces admin role and delegates to service")
    void enableUserDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser user = sampleUser();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.activateUser(user)).thenReturn(user);

        final SystemUser result = controller.enableUser(user);

        assertSame(user, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).activateUser(user);
    }

    @Test
    @DisplayName("repeated disable command is handled safely")
    void repeatedDisableIsHandledSafely() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser user = sampleUser();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.deactivateUser(user)).thenReturn(user);

        assertDoesNotThrow(() -> {
            controller.disableUser(user);
            controller.disableUser(user);
        });

        verify(authz, times(2)).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc, times(2)).deactivateUser(user);
    }

    @Test
    @DisplayName("only admin can disable users")
    void disableUserRequiresAdminAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser user = sampleUser();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalStateException.class, () -> controller.disableUser(user));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
    }

    @Test
    @DisplayName("activeUsers enforces admin role and delegates to service")
    void activeUsersDelegatesToService() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser active = sampleUser();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.activeUsers()).thenReturn(List.of(active));

        final Iterable<SystemUser> result = controller.activeUsers();

        assertTrue(StreamSupport.stream(result.spliterator(), false).anyMatch(u -> u == active));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).activeUsers();
    }

    @Test
    @DisplayName("inactiveUsers returns only users with isActive false")
    void inactiveUsersFiltersInactiveOnly() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();
        final SystemUser activeUser = sampleUser();
        final SystemUser inactiveUser = mock(SystemUser.class);

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(inactiveUser.isActive()).thenReturn(false);
        when(userSvc.allUsers()).thenReturn(List.of(activeUser, inactiveUser));

        final Iterable<SystemUser> result = controller.inactiveUsers();

        final List<SystemUser> collected = StreamSupport.stream(result.spliterator(), false).toList();
        assertTrue(collected.contains(inactiveUser));
        assertTrue(collected.stream().noneMatch(u -> u == activeUser));
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        verify(userSvc).allUsers();
    }

    @Test
    @DisplayName("activeUsers requires admin authorization")
    void activeUsersRequiresAdminAuthorization() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController controller = new DisableEnableUserController();

        setField(controller, "authz", authz);
        setField(controller, "userSvc", userSvc);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);

        assertThrows(IllegalStateException.class, controller::activeUsers);
        assertThrows(IllegalStateException.class, controller::inactiveUsers);
        verify(authz, times(2)).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
    }

    @Test
    @DisplayName("user list reflects updated status after disable")
    void listUsersReflectsUpdatedStateAfterDisable() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final DisableEnableUserController disableEnableController = new DisableEnableUserController();
        final ListUsersController listController = new ListUsersController();
        final SystemUser activeUser = sampleUser();
        final SystemUser inactiveUser = sampleUser();

        setField(disableEnableController, "authz", authz);
        setField(disableEnableController, "userSvc", userSvc);
        setField(listController, "authz", authz);
        setField(listController, "userSvc", userSvc);

        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN);
        when(userSvc.deactivateUser(activeUser)).thenReturn(inactiveUser);
        when(userSvc.allUsers()).thenReturn(List.of(inactiveUser));

        disableEnableController.disableUser(activeUser);
        final Iterable<SystemUser> users = listController.allUsers();

        assertTrue(StreamSupport.stream(users.spliterator(), false).anyMatch(u -> u == inactiveUser));
        verify(userSvc).deactivateUser(activeUser);
        verify(userSvc).allUsers();
    }

    private static SystemUser sampleUser() {
        return UserBuilderHelper.builder()
                .withUsername("sample")
                .withPassword("Password1")
                .withName("Sample", "User")
                .withEmail("sample@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
