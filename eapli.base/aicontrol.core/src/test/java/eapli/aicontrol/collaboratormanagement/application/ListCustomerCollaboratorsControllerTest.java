package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListCustomerCollaboratorsControllerTest {

    private static void injectAuth(Object controller, AuthorizationService authz)
            throws Exception {

        final Field field = controller.getClass().getDeclaredField("authz");
        field.setAccessible(true);
        field.set(controller, authz);
    }

    @Test
    void controllerRequiresBackofficeRole() throws Exception {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final CustomerCollaboratorRepository repo = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService validation = mock(CustomerValidationService.class);

        final ListCustomerCollaboratorsController controller =
                new ListCustomerCollaboratorsController(repo, validation);

        injectAuth(controller, authz);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        assertThrows(IllegalStateException.class,
                () -> controller.listCollaborators(
                        CustomerType.AIR_TRANSPORT_COMPANY,
                        "TAP"
                ));

        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    void controllerDelegatesToService() throws Exception {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final CustomerCollaboratorRepository repo = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService validation = mock(CustomerValidationService.class);

        final ListCustomerCollaboratorsController controller =
                new ListCustomerCollaboratorsController(repo, validation);

        injectAuth(controller, authz);

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        when(repo.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(List.of());

        final var result = controller.listCollaborators(
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP"
        );

        assertNotNull(result);

        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }

    @Test
    void controllerWorksForAirControlAreaToo() throws Exception {

        final AuthorizationService authz = mock(AuthorizationService.class);
        final CustomerCollaboratorRepository repo = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService validation = mock(CustomerValidationService.class);

        final ListCustomerCollaboratorsController controller =
                new ListCustomerCollaboratorsController(repo, validation);

        injectAuth(controller, authz);

        doNothing()
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);

        when(repo.findByCustomer(CustomerType.AIR_CONTROL_AREA, "PT01"))
                .thenReturn(List.of());

        final var result = controller.listCollaborators(
                CustomerType.AIR_CONTROL_AREA,
                "PT01"
        );

        assertNotNull(result);

        verify(authz)
                .ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
    }
}