package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterCustomerCollaboratorServiceTest {

    @Test
    void registerSavesCollaboratorForAirTransportCompany() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        final CustomerCollaborator expected = new CustomerCollaborator(
                "atcc@tap.pt", "+351912345678", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Operations");

        when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(false);
        when(repository.save(any(CustomerCollaborator.class))).thenReturn(expected);

        final CustomerCollaborator result = service.registerCustomerCollaborator(
                CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
                "+351912345678", "Operations");

        assertSame(expected, result);
        verify(customerValidationService).ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        verify(userManagementService).registerNewUser(
                eq("atcc"), eq("Password1"), eq("Ana"), eq("Costa"), eq("atcc@tap.pt"),
                eq(Set.of(AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR)), any());
        verify(repository).save(any(CustomerCollaborator.class));
    }

    @Test
    void registerSavesCollaboratorForAirControlArea() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        when(repository.existsByEmailAndCustomer("fco@north.pt", CustomerType.AIR_CONTROL_AREA, "PT_NORTH"))
                .thenReturn(false);
        when(repository.save(any(CustomerCollaborator.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registerCustomerCollaborator(
                CustomerType.AIR_CONTROL_AREA, "PT_NORTH", "fco@north.pt", "Bruno Silva",
                "+351934567890", "Coordination");

        verify(userManagementService).registerNewUser(
                eq("fco"), eq("Password1"), eq("Bruno"), eq("Silva"), eq("fco@north.pt"),
                eq(Set.of(AiControlRoles.FLIGHT_CONTROL_OPERATOR)), any());
    }

    @Test
    void registerRejectsDuplicateCollaborator() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.registerCustomerCollaborator(
                CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
                "+351912345678", "Operations"));

        verify(userManagementService, never()).registerNewUser(any(), any(), any(), any(), any(), anySet(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void registerRejectsInvalidName() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.registerCustomerCollaborator(
                CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana",
                "+351912345678", "Operations"));
    }

    @Test
    void registerRejectsInvalidEmail() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        when(repository.existsByEmailAndCustomer("invalid-email", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> service.registerCustomerCollaborator(
                CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "invalid-email", "Ana Costa",
                "+351912345678", "Operations"));
    }

    @Test
    void registerRollsBackCollaboratorWhenUserCreationFails() {
        final CustomerCollaboratorRepository repository = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService customerValidationService = mock(CustomerValidationService.class);
        final UserManagementService userManagementService = mock(UserManagementService.class);
        final RegisterCustomerCollaboratorService service = new RegisterCustomerCollaboratorService(
                repository, customerValidationService, userManagementService);

        when(repository.existsByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(false);
        when(repository.save(any(CustomerCollaborator.class))).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new IllegalStateException("user registration failed")).when(userManagementService).registerNewUser(
                any(), any(), any(), any(), any(), anySet(), any());

        assertThrows(IllegalStateException.class, () -> service.registerCustomerCollaborator(
                CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "atcc@tap.pt", "Ana Costa",
                "+351912345678", "Operations"));

        verify(repository).deleteByEmailAndCustomer("atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
    }
}
