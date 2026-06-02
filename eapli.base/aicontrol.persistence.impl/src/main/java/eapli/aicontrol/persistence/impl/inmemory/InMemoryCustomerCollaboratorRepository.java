package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import eapli.aicontrol.collaboratormanagement.repositories.CustomerCollaboratorRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class InMemoryCustomerCollaboratorRepository implements CustomerCollaboratorRepository {

    private final Map<String, CustomerCollaborator> collaboratorsByKey = new LinkedHashMap<>();

    @Override
    public boolean existsByEmailAndCustomer(final String email, final CustomerType customerType,
                                            final String customerRef) {
        return collaboratorsByKey.containsKey(compositeKey(email, customerType, customerRef));
    }

    @Override
    public CustomerCollaborator save(final CustomerCollaborator collaborator) {
        collaboratorsByKey.put(
                compositeKey(collaborator.email(), collaborator.customerType(), collaborator.customerRef()),
                collaborator);
        return collaborator;
    }

    @Override
    public void deleteByEmailAndCustomer(final String email, final CustomerType customerType, final String customerRef) {
        collaboratorsByKey.remove(compositeKey(email, customerType, customerRef));
    }

    @Override
    public List<CustomerCollaborator> findByCustomer(final CustomerType customerType, final String customerRef) {
        final List<CustomerCollaborator> result = new ArrayList<>();
        final String normalizedRef = customerRef == null ? "" : customerRef.trim().toLowerCase(Locale.ROOT);
        for (final CustomerCollaborator collaborator : collaboratorsByKey.values()) {
            if (collaborator.customerType() == customerType
                    && collaborator.customerRef().toLowerCase(Locale.ROOT).equals(normalizedRef)) {
                result.add(collaborator);
            }
        }
        result.sort(Comparator.comparing(CustomerCollaborator::email, String.CASE_INSENSITIVE_ORDER));
        return result;
    }

    private static String compositeKey(final String email, final CustomerType customerType, final String customerRef) {
        return email.trim().toLowerCase(Locale.ROOT) + "|"
                + customerType.name() + "|"
                + customerRef.trim().toLowerCase(Locale.ROOT);
    }
}
