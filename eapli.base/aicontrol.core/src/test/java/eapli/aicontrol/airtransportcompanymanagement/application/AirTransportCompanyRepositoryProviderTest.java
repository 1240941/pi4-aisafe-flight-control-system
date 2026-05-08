package eapli.aicontrol.airtransportcompanymanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class AirTransportCompanyRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(IllegalStateException.class, AirTransportCompanyRepositoryProvider::get);
    }
}