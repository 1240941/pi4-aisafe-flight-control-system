package eapli.aicontrol.usermanagement.repositories;

import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FrameworkBackofficeUserRepositoryTest {

    @Test
    @DisplayName("existsByEmail and existsByUsername evaluate from framework repository")
    void existsByEmailAndUsernameEvaluateFromFrameworkRepository() {
        final UserRepository userRepository = mock(UserRepository.class);
        final FrameworkBackofficeUserRepository repository = new FrameworkBackofficeUserRepository(userRepository);

        final String username = "repoUser";
        final String email = "repo@aicontrol.local";
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("Password1")
                .withName("Repo", "User")
                .withEmail(email)
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        when(userRepository.findAll()).thenReturn(List.of());
        when(userRepository.ofIdentity(Username.valueOf(username))).thenReturn(Optional.empty());
        assertFalse(repository.existsByEmail(new UserEmail(email)));
        assertFalse(repository.existsByUsername(username));

        when(userRepository.findAll()).thenReturn(List.of(user));
        when(userRepository.ofIdentity(Username.valueOf(username))).thenReturn(Optional.of(user));
        assertTrue(repository.existsByEmail(new UserEmail(email)));
        assertTrue(repository.existsByUsername(username));

        repository.save(user);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("existsByEmail matches case-insensitively against stored email")
    void existsByEmailMatchesIgnoreCase() {
        final UserRepository userRepository = mock(UserRepository.class);
        final FrameworkBackofficeUserRepository repository = new FrameworkBackofficeUserRepository(userRepository);

        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("u1")
                .withPassword("Password1")
                .withName("A", "B")
                .withEmail("MixedCase@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        when(userRepository.findAll()).thenReturn(List.of(user));
        assertTrue(repository.existsByEmail(new UserEmail("mixedcase@aicontrol.local")));
    }

    @Test
    @DisplayName("existsByEmail scans list until match")
    void existsByEmailFindsMatchInLoop() {
        final UserRepository userRepository = mock(UserRepository.class);
        final FrameworkBackofficeUserRepository repository = new FrameworkBackofficeUserRepository(userRepository);

        final SystemUser other = UserBuilderHelper.builder()
                .withUsername("other")
                .withPassword("Password1")
                .withName("O", "T")
                .withEmail("other@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();
        final SystemUser target = UserBuilderHelper.builder()
                .withUsername("target")
                .withPassword("Password1")
                .withName("T", "G")
                .withEmail("target@aicontrol.local")
                .withRoles(AiControlRoles.BACKOFFICE_OPERATOR)
                .build();

        when(userRepository.findAll()).thenReturn(List.of(other, target));
        assertTrue(repository.existsByEmail(new UserEmail("target@aicontrol.local")));
    }

    @Test
    @DisplayName("delegates CRUD-style operations to underlying UserRepository")
    void delegatesStandardRepositoryOperations() {
        final UserRepository userRepository = mock(UserRepository.class);
        final FrameworkBackofficeUserRepository repository = new FrameworkBackofficeUserRepository(userRepository);

        final Username un = Username.valueOf("x");
        final SystemUser su = mock(SystemUser.class);

        when(userRepository.findAll()).thenReturn(List.of());
        when(userRepository.count()).thenReturn(3L);
        when(userRepository.containsOfIdentity(un)).thenReturn(true);
        when(userRepository.ofIdentity(un)).thenReturn(Optional.of(su));

        assertFalse(repository.findAll().iterator().hasNext());
        assertEquals(3L, repository.count());
        assertTrue(repository.containsOfIdentity(un));
        assertEquals(Optional.of(su), repository.ofIdentity(un));

        repository.delete(su);
        repository.deleteOfIdentity(un);
        verify(userRepository).delete(su);
        verify(userRepository).deleteOfIdentity(un);
    }
}
