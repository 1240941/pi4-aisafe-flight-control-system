package eapli.aicontrol.pilotmanagement.application;

import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeactivatePilotControllerTest {

    @Test
    void deactivateDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DeactivatePilotService service = mock(DeactivatePilotService.class);
        final UserSession session = mock(UserSession.class);
        final var user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc.alsafe@alsafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final Pilot deactivated = pilot("pilot@alsafe.com", PilotStatus.INACTIVE);
        when(service.deactivatePilot("pilot@alsafe.com", "atcc.alsafe@alsafe.com")).thenReturn(deactivated);

        final DeactivatePilotController controller = new DeactivatePilotController(authz, service);
        final Pilot result = controller.deactivatePilot("pilot@alsafe.com");

        assertSame(deactivated, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        verify(service).deactivatePilot("pilot@alsafe.com", "atcc.alsafe@alsafe.com");
    }

    @Test
    void deactivateFailsWhenNotAuthorized() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DeactivatePilotService service = mock(DeactivatePilotService.class);
        doThrow(new IllegalStateException("forbidden")).when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final DeactivatePilotController controller = new DeactivatePilotController(authz, service);

        assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot("pilot@alsafe.com"));
    }

    @Test
    void deactivateFailsWhenSessionMissing() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final DeactivatePilotService service = mock(DeactivatePilotService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final DeactivatePilotController controller = new DeactivatePilotController(authz, service);

        assertThrows(IllegalStateException.class,
                () -> controller.deactivatePilot("pilot@alsafe.com"));
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new DeactivatePilotController(null, mock(DeactivatePilotService.class)));
        assertThrows(NullPointerException.class,
                () -> new DeactivatePilotController(mock(AuthorizationService.class), null));
    }

    private static Pilot pilot(final String email, final PilotStatus status) {
        return new Pilot(
                new UserEmail(email),
                "Pilot Name",
                new PhoneNumber("912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "ALSafe",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                status);
    }
}
