package eapli.aicontrol.collaboratormanagement.application;

import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultCustomerValidationServiceTest {

    @Test
    void ensureCustomerExistsRejectsBlankCustomerRef() {
        final DefaultCustomerValidationService service = new DefaultCustomerValidationService();

        assertThrows(IllegalArgumentException.class,
                () -> service.ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, " "));
    }

    @Test
    void ensureCustomerExistsSkipsLookupForAirTransportCompany() {
        final DefaultCustomerValidationService service = new DefaultCustomerValidationService();

        assertDoesNotThrow(() -> service.ensureCustomerExists(CustomerType.AIR_TRANSPORT_COMPANY, "TAP"));
    }

    @Test
    void ensureCustomerExistsRejectsUnknownAirControlArea() {
        final DefaultCustomerValidationService service = new DefaultCustomerValidationService();

        assertThrows(IllegalArgumentException.class,
                () -> service.ensureCustomerExists(CustomerType.AIR_CONTROL_AREA, "UNKNOWN_AREA"));
    }
}