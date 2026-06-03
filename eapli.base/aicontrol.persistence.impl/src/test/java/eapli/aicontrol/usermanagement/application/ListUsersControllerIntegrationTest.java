package eapli.aicontrol.usermanagement.application;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.StreamSupport;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import eapli.aicontrol.infrastructure.persistence.PersistenceContext;
import eapli.aicontrol.usermanagement.domain.AiControlPasswordPolicy;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

class ListUsersControllerIntegrationTest {

    @BeforeAll
    static void configureRealAuthzRegistry() {
        final UserRepository users = PersistenceContext.repositories().users();
        AuthzRegistry.configure(users, new AiControlPasswordPolicy(), new PlainTextEncoder());
    }

    @Test
    @DisplayName("list users reads persisted users from configured repository")
    void listUsersReadsPersistedUsersFromRepository() throws Exception {
        final UserRepository users = PersistenceContext.repositories().users();
        final var userSvc = AuthzRegistry.userService();

        final String uniqueSuffix = String.valueOf(System.nanoTime());
        final SystemUser enabledUser = UserBuilderHelper.builder()
                .withUsername("enabled" + uniqueSuffix)
                .withPassword("Password1")
                .withName("Enabled", "User")
                .withEmail("enabled" + uniqueSuffix + "@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        final SystemUser secondUser = UserBuilderHelper.builder()
                .withUsername("disabled" + uniqueSuffix)
                .withPassword("Password1")
                .withName("Disabled", "User")
                .withEmail("disabled" + uniqueSuffix + "@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        users.save(enabledUser);
        users.save(secondUser);

        final AuthorizationService authzAlwaysAdmin = mock(AuthorizationService.class);
        doNothing().when(authzAlwaysAdmin).ensureAuthenticatedUserHasAnyOf(AiControlRoles.ADMIN, AiControlRoles.BACKOFFICE_OPERATOR);

        final ListUsersController controller = new ListUsersController();
        setField(controller, "authz", authzAlwaysAdmin);
        setField(controller, "userSvc", userSvc);

        final Iterable<SystemUser> listedUsers = controller.allUsers();
        final List<SystemUser> listedAsList = StreamSupport.stream(listedUsers.spliterator(), false).toList();

        assertTrue(listedAsList.stream().anyMatch(u -> u.username().toString().equals("enabled" + uniqueSuffix)));
        assertTrue(listedAsList.stream().anyMatch(u -> u.username().toString().equals("disabled" + uniqueSuffix)));
    }

    private static void setField(final Object target, final String fieldName, final Object value) throws Exception {
        final Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
