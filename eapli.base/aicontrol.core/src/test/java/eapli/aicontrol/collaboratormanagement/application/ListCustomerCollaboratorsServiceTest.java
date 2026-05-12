package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListCustomerCollaboratorsServiceTest {

    @Test
    void listCollaboratorsReturnsMappedDTOs() {

        final CustomerCollaboratorRepository repo =
                mock(CustomerCollaboratorRepository.class);

        final CustomerValidationService validation =
                mock(CustomerValidationService.class);

        final ListCustomerCollaboratorsService service =
                new ListCustomerCollaboratorsService(repo, validation);

        final CustomerCollaborator collaborator =
                mock(CustomerCollaborator.class);

        when(collaborator.email()).thenReturn("a@b.com");
        when(collaborator.phoneNumber()).thenReturn("+351900000000");
        when(collaborator.customerRef()).thenReturn("TAP");
        when(collaborator.position()).thenReturn("Ops");

        when(repo.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP"))
                .thenReturn(List.of(collaborator));

        final var result =
                service.listCollaborators(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");

        assertEquals(1, result.size());
        assertEquals("a@b.com", result.get(0).email());

        verify(validation).ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        verify(repo).findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
    }

    @Test
    void listCollaboratorsRejectsBlankCustomerRef() {

        final CustomerCollaboratorRepository repo = mock(CustomerCollaboratorRepository.class);
        final CustomerValidationService validation = mock(CustomerValidationService.class);

        final ListCustomerCollaboratorsService service =
                new ListCustomerCollaboratorsService(repo, validation);

        assertThrows(IllegalArgumentException.class,
                () -> service.listCollaborators(CustomerType.AIR_CONTROL_AREA, "   "));

        verifyNoInteractions(repo);
        verifyNoInteractions(validation);
    }
}