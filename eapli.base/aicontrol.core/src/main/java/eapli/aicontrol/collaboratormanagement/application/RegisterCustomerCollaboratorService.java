package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.time.util.CurrentTimeCalendars;

import java.util.Set;

public class RegisterCustomerCollaboratorService {
    private static final String DEFAULT_PASSWORD = "Password1";
    private final CustomerCollaboratorRepository repository;
    private final CustomerValidationService customerValidationService;
    private final UserManagementService userManagementService;
    public RegisterCustomerCollaboratorService(final CustomerCollaboratorRepository repository, final CustomerValidationService customerValidationService, final UserManagementService userManagementService) {
        this.repository = repository;
        this.customerValidationService = customerValidationService;
        this.userManagementService = userManagementService;
    }
    public CustomerCollaborator registerCustomerCollaborator(final CustomerType customerType, final String customerRef, final String email, final String fullName, final String phoneNumber, final String position) {
        customerValidationService.ensureCustomerExists(customerType, customerRef);
        if (repository.existsByEmailAndCustomer(email, customerType, customerRef)) throw new IllegalArgumentException("Collaborator already exists for this customer");
        final String[] nameParts = splitName(fullName);
        final String username = usernameFromEmail(email);
        final CustomerCollaborator collaborator = new CustomerCollaborator(email, phoneNumber, customerType, customerRef, position);
        final CustomerCollaborator savedCollaborator = repository.save(collaborator);
        try {
            userManagementService.registerNewUser(username, DEFAULT_PASSWORD, nameParts[0], nameParts[1], email, Set.of(resolveRole(customerType)), CurrentTimeCalendars.now());
            return savedCollaborator;
        } catch (final RuntimeException ex) {
            repository.deleteByEmailAndCustomer(email, customerType, customerRef);
            throw new IllegalStateException("Unable to register system user for collaborator", ex);
        }
    }
    private static String usernameFromEmail(final String email) {
        if (email == null || email.trim().isEmpty()) throw new IllegalArgumentException("email must not be blank");
        final int at = email.indexOf('@');
        if (at <= 0) throw new IllegalArgumentException("email must contain a valid username and '@'");
        return email.substring(0, at);
    }
    private static String[] splitName(final String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) throw new IllegalArgumentException("fullName must not be blank");
        final String normalized = fullName.trim();
        final int sep = normalized.indexOf(' ');
        if (sep <= 0 || sep == normalized.length() - 1) throw new IllegalArgumentException("fullName must contain first name and last name");
        return new String[]{normalized.substring(0, sep), normalized.substring(sep + 1).trim()};
    }
    private static Role resolveRole(final CustomerType customerType) {
        if (customerType == CustomerType.AIR_TRANSPORT_COMPANY) {
            return AiControlRoles.AIR_TRANSPORT_COMPANY_COLLABORATOR;
        }
        if (customerType == CustomerType.AIR_CONTROL_AREA) {
            return AiControlRoles.FLIGHT_CONTROL_OPERATOR;
        }
        throw new MatchException(null, null);
    }
}
