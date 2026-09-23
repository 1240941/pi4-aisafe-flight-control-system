package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JpaCustomerCollaboratorRepositoryTest {

    private JpaCustomerCollaboratorRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaCustomerCollaboratorRepository();
        repository.deleteAllForTests();
    }

    @Test
    void saveExistsFindByAndDeleteWork() {
        final CustomerCollaborator collaborator = new CustomerCollaborator(
                "ana@tap.pt", "+351912345678", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Operations");

        assertTrue(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP").isEmpty());
        repository.save(collaborator);

        assertTrue(repository.existsByEmailAndCustomer("ANA@TAP.PT", CustomerType.AIR_TRANSPORT_COMPANY, "tap"));
        final List<CustomerCollaborator> found =
                repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        assertEquals(1, found.size());
        assertEquals("Operations", found.getFirst().position());

        repository.deleteByEmailAndCustomer("ana@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        assertTrue(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP").isEmpty());
    }
}
