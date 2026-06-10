package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserSession;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddAircraftToFleetControllerTest {

    @Test
    void addDelegatesWhenAuthorizedWithSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AddAircraftToFleetService service = mock(AddAircraftToFleetService.class);
        final UserSession session = mock(UserSession.class);
        final SystemUser user = UserBuilderHelper.builder()
                .withUsername("atcc")
                .withPassword("Password1")
                .withName("AT", "CC")
                .withEmail("atcc@aisafe.com")
                .withRoles(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)
                .build();
        when(authz.session()).thenReturn(Optional.of(session));
        when(session.authenticatedUser()).thenReturn(user);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final LocalDate manufactureDate = LocalDate.of(2018, 6, 15);
        final FleetAircraft saved = new FleetAircraft("CS-X", "AISafe", "737-800", "Boeing", 189,
                manufactureDate, OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0);
        when(service.addAircraftToMyCompanyFleet(
                "atcc@aisafe.com", "CS-X", "737-800", "Boeing", manufactureDate, OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0)).thenReturn(saved);

        final AddAircraftToFleetController controller = new AddAircraftToFleetController(authz, service);
        controller.addAircraft("CS-X", "737-800", "Boeing", manufactureDate, OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0);

        verify(service).addAircraftToMyCompanyFleet(
                "atcc@aisafe.com", "CS-X", "737-800", "Boeing", manufactureDate, OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0);
    }

    @Test
    void addRequiresAuthorization() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AddAircraftToFleetService service = mock(AddAircraftToFleetService.class);
        doThrow(new IllegalStateException("forbidden"))
                .when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);

        final AddAircraftToFleetController controller = new AddAircraftToFleetController(authz, service);
        assertThrows(IllegalStateException.class, () -> controller.addAircraft(
                "CS-X", "737-800", "Boeing", LocalDate.now(), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0));
    }

    @Test
    void addRequiresSession() {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AddAircraftToFleetService service = mock(AddAircraftToFleetService.class);
        doNothing().when(authz).ensureAuthenticatedUserHasAnyOf(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR);
        when(authz.session()).thenReturn(Optional.empty());

        final AddAircraftToFleetController controller = new AddAircraftToFleetController(authz, service);
        assertThrows(IllegalStateException.class, () -> controller.addAircraft(
                "CS-X", "737-800", "Boeing", LocalDate.now(), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 100, 0, 0));
    }
}
