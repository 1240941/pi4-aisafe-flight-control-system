package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;

public interface CustomerValidationService {
    void ensureCustomerExists(CustomerType customerType, String customerRef);
}
