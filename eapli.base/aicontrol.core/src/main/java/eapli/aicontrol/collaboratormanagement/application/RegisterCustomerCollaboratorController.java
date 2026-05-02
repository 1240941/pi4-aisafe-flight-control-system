package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.application.UserManagementService;

@UseCaseController
public class RegisterCustomerCollaboratorController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterCustomerCollaboratorService service;

    public RegisterCustomerCollaboratorController() {
        this(CustomerCollaboratorRepositoryProvider.get(), AuthzRegistry.userService(), (customerType, customerRef) -> {
            throw new UnsupportedOperationException("CustomerValidationService implementation not configured");
        });
    }

    RegisterCustomerCollaboratorController(final CustomerCollaboratorRepository repository,
                                           final UserManagementService userManagementService,
                                           final CustomerValidationService customerValidationService) {
        this.service = new RegisterCustomerCollaboratorService(repository, customerValidationService, userManagementService);
    }

    public CustomerCollaborator registerCustomerCollaborator(final CustomerType customerType, final String customerRef,
                                                             final String email, final String fullName,
                                                             final String phoneNumber, final String position) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.BACKOFFICE_OPERATOR);
        return service.registerCustomerCollaborator(customerType, customerRef, email, fullName, phoneNumber, position);
    }
}
