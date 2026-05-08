package eapli.aicontrol.usermanagement.repositories;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainUserRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(IllegalStateException.class, DomainUserRepositoryProvider::get);
    }
}