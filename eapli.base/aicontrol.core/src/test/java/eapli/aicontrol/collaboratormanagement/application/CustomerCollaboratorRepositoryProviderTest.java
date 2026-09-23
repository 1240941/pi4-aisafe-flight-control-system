package eapli.aicontrol.collaboratormanagement.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerCollaboratorRepositoryProviderTest {

    @Test
    void getThrowsWhenImplementationIsNotAvailableInCoreClasspath() {
        assertThrows(IllegalStateException.class, CustomerCollaboratorRepositoryProvider::get);
    }
}
