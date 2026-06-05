package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.pilotmanagement.repositories.PilotRepository;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ListPilotRosterControllerTest {

    @Test
    void listRosterRequiresCollaboratorRole() {

        AuthorizationService authz = mock(AuthorizationService.class);
        PilotRepository pilotRepo = mock(PilotRepository.class);
        DomainUserRepository userRepo = mock(DomainUserRepository.class);

        ListPilotRosterController controller =
                new ListPilotRosterController(authz, pilotRepo, userRepo);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                () -> controller.listRoster());

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verifyNoInteractions(pilotRepo);
    }

    @Test
    void listRosterFailsWhenSessionMissing() {

        AuthorizationService authz = mock(AuthorizationService.class);
        PilotRepository pilotRepo = mock(PilotRepository.class);
        DomainUserRepository userRepo = mock(DomainUserRepository.class);

        ListPilotRosterController controller =
                new ListPilotRosterController(authz, pilotRepo, userRepo);

        doNothing().when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        when(authz.session()).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                controller::listRoster);

        verifyNoInteractions(pilotRepo);
    }

    @Test
    void authorizationCheckedBeforeSessionLookup() {

        AuthorizationService authz = mock(AuthorizationService.class);
        PilotRepository pilotRepo = mock(PilotRepository.class);
        DomainUserRepository userRepo = mock(DomainUserRepository.class);

        ListPilotRosterController controller =
                new ListPilotRosterController(authz, pilotRepo, userRepo);

        when(authz.session()).thenThrow(new RuntimeException("session should not be called"));

        doThrow(new IllegalStateException("auth failed"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(any());

        assertThrows(IllegalStateException.class,
                controller::listRoster);

        verify(authz).ensureAuthenticatedUserHasAnyOf(any());
        verify(authz, never()).session();
    }
}