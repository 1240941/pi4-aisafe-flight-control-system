package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

import java.util.ArrayList;
import java.util.List;

public class ListCustomerCollaboratorsService {

    private final CustomerCollaboratorRepository repository;
    private final CustomerValidationService validationService;

    public ListCustomerCollaboratorsService(
            final CustomerCollaboratorRepository repository,
            final CustomerValidationService validationService) {

        this.repository = repository;
        this.validationService = validationService;
    }

    public List<CustomerCollaboratorDTO> listCollaborators(
            final CustomerType customerType,
            final String customerRef) {

        validate(customerRef);


        validationService.ensureCustomerExists(customerType, customerRef);

        final Iterable<CustomerCollaborator> collaborators =
                repository.findByCustomer(
                        customerType,
                        customerRef.trim()
                );

        final List<CustomerCollaboratorDTO> result = new ArrayList<>();

        for (final CustomerCollaborator collaborator : collaborators) {
            result.add(toDTO(collaborator));
        }

        return result;
    }

    private CustomerCollaboratorDTO toDTO(final CustomerCollaborator c) {
        return new CustomerCollaboratorDTO(
                c.email(),
                c.phoneNumber(),
                c.customerRef(),
                c.position()
        );
    }

    private void validate(final String customerRef) {
        if (customerRef == null || customerRef.trim().isEmpty()) {
            throw new IllegalArgumentException("customerRef must not be blank");
        }
    }
}