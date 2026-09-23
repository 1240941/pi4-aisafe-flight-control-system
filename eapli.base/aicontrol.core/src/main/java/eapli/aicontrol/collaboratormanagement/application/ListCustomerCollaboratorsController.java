package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.util.List;

@UseCaseController
public class ListCustomerCollaboratorsController {

    private final AuthorizationService authz =
            AuthzRegistry.authorizationService();

    private final ListCustomerCollaboratorsService service;

    public ListCustomerCollaboratorsController() {

        this(
                CustomerCollaboratorRepositoryProvider.get(),
                new DefaultCustomerValidationService()
        );
    }

    ListCustomerCollaboratorsController(
            final CustomerCollaboratorRepository repository,
            final CustomerValidationService validationService) {

        this.service =
                new ListCustomerCollaboratorsService(
                        repository,
                        validationService
                );
    }

    public List<CustomerCollaboratorDTO> listCollaborators(
            final CustomerType customerType,
            final String customerRef) {

        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.BACKOFFICE_OPERATOR
        );

        return service.listCollaborators(
                customerType,
                customerRef
        );
    }
}