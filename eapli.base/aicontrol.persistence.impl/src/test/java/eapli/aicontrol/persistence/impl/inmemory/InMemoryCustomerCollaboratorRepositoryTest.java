package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCustomerCollaboratorRepositoryTest {

    private InMemoryCustomerCollaboratorRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryCustomerCollaboratorRepository();
    }

    @Test
    void saveExistsFindByAndDeleteWork() {
        final CustomerCollaborator collaborator = new CustomerCollaborator(
                "ana@tap.pt", "+351912345678", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Operations");

        assertTrue(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP").isEmpty());
        assertSame(collaborator, repository.save(collaborator));

        assertTrue(repository.existsByEmailAndCustomer("ANA@TAP.PT", CustomerType.AIR_TRANSPORT_COMPANY, "tap"));
        assertEquals(1, repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP").size());

        repository.deleteByEmailAndCustomer("ana@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP");
        assertTrue(repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP").isEmpty());
    }

    @Test
    void findByCustomerReturnsMultipleCollaborators() {
        repository.save(new CustomerCollaborator("a@tap.pt", "+1", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Ops"));
        repository.save(new CustomerCollaborator("b@tap.pt", "+2", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "HR"));

        final List<CustomerCollaborator> result =
                repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");

        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(c -> c.email().equals("a@tap.pt")));
        assertTrue(result.stream().anyMatch(c -> c.email().equals("b@tap.pt")));
    }
}
