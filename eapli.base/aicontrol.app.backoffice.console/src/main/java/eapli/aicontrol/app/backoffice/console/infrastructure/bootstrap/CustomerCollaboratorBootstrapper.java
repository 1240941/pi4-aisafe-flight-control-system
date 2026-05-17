package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.collaboratormanagement.application.CustomerCollaboratorRepositoryProvider;
import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

/**
 * Links bootstrap users to customers in {@code CUSTOMER_COLLABORATOR} (US062 list).
 * {@link UserBootstrapper} creates accounts only; this table is what the list query uses.
 */
public class CustomerCollaboratorBootstrapper {

    private final CustomerCollaboratorRepository repository = CustomerCollaboratorRepositoryProvider.get();

    public boolean execute() {
        try {
            safeCollaborator(
                    "atcc.alsafe@alsafe.com",
                    "+351966666666",
                    CustomerType.AIR_TRANSPORT_COMPANY,
                    "AISafe",
                    "Dispatcher");
            safeCollaborator(
                    "aca.north@aicontrol.local",
                    "+351955555555",
                    CustomerType.AIR_CONTROL_AREA,
                    "PT_NORTH",
                    "Coordinator");
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }

    private void safeCollaborator(final String email, final String phone,
                                  final CustomerType customerType, final String customerRef,
                                  final String position) {
        if (repository.existsByEmailAndCustomer(email, customerType, customerRef)) {
            return;
        }
        try {
            repository.save(new CustomerCollaborator(email, phone, customerType, customerRef, position));
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            // idempotent bootstrap
        }
    }
}
