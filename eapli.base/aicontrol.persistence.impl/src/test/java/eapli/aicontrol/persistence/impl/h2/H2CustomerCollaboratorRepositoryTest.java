package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class H2CustomerCollaboratorRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2CustomerCollaboratorRepository repository =
            new H2CustomerCollaboratorRepository();

    @BeforeEach
    void cleanup() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from CUSTOMER_COLLABORATOR");
        }
    }



    @Test
    void saveAndFindByCustomerWorks() {

        final CustomerCollaborator collaborator =
                new CustomerCollaborator(
                        "ana@tap.pt",
                        "+351912345678",
                        CustomerType.AIR_TRANSPORT_COMPANY,
                        "TAP",
                        "Operations"
                );

        assertTrue(repository.findByCustomer(
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP").isEmpty());

        final CustomerCollaborator saved = repository.save(collaborator);
        assertSame(collaborator, saved);

        List<CustomerCollaborator> result =
                repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");

        assertEquals(1, result.size());
        assertEquals("ana@tap.pt", result.get(0).email());
        assertEquals("Operations", result.get(0).position());
    }


    @Test
    void existsByEmailAndCustomerWorks() {

        final CustomerCollaborator collaborator =
                new CustomerCollaborator(
                        "ana@tap.pt",
                        "+351912345678",
                        CustomerType.AIR_TRANSPORT_COMPANY,
                        "TAP",
                        "Operations"
                );

        repository.save(collaborator);

        assertTrue(repository.existsByEmailAndCustomer(
                "ana@tap.pt",
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP"
        ));

        assertTrue(repository.existsByEmailAndCustomer(
                "ANA@TAP.PT",
                CustomerType.AIR_TRANSPORT_COMPANY,
                "tap"
        ));
    }

    @Test
    void deleteByEmailAndCustomerRemovesCollaborator() {

        final CustomerCollaborator collaborator =
                new CustomerCollaborator(
                        "ana@tap.pt",
                        "+351912345678",
                        CustomerType.AIR_TRANSPORT_COMPANY,
                        "TAP",
                        "Operations"
                );

        repository.save(collaborator);

        repository.deleteByEmailAndCustomer(
                "ana@tap.pt",
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP"
        );

        assertTrue(repository.findByCustomer(
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP").isEmpty());
    }

    @Test
    void findByCustomerReturnsMultipleCollaborators() {

        repository.save(new CustomerCollaborator(
                "a@tap.pt", "+1",
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP", "Ops"
        ));

        repository.save(new CustomerCollaborator(
                "b@tap.pt", "+2",
                CustomerType.AIR_TRANSPORT_COMPANY,
                "TAP", "HR"
        ));

        List<CustomerCollaborator> result =
                repository.findByCustomer(CustomerType.AIR_TRANSPORT_COMPANY, "TAP");

        assertEquals(2, result.size());

        assertTrue(StreamSupport.stream(result.spliterator(), false)
                .anyMatch(c -> c.email().equals("a@tap.pt")));

        assertTrue(StreamSupport.stream(result.spliterator(), false)
                .anyMatch(c -> c.email().equals("b@tap.pt")));
    }

    @Test
    void findByCustomerReturnsEmptyWhenNoData() {

        List<CustomerCollaborator> result =
                repository.findByCustomer(CustomerType.AIR_CONTROL_AREA, "NONE");

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}