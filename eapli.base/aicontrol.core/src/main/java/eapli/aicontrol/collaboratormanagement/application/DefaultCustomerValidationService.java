package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.airportmanagement.application.H2AirControlAreaRepository;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;

public class DefaultCustomerValidationService implements CustomerValidationService {
    private final H2AirControlAreaRepository airControlAreaRepository = new H2AirControlAreaRepository();

    @Override
    public void ensureCustomerExists(final CustomerType customerType, final String customerRef) {
        if (customerRef == null || customerRef.trim().isEmpty()) {
            throw new IllegalArgumentException("customerRef must not be blank");
        }

        if (customerType == CustomerType.AIR_CONTROL_AREA
                && airControlAreaRepository.findByAreaCode(customerRef).isEmpty()) {
            throw new IllegalArgumentException("Air Control Area not found: " + customerRef);
        }
    }
}
