package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.collaboratormanagement.domain.CustomerCollaborator;
import eapli.aicontrol.collaboratormanagement.domain.CustomerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2CustomerCollaboratorRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2CustomerCollaboratorRepository repository = new H2CustomerCollaboratorRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from CUSTOMER_COLLABORATOR");
        }
    }

    @Test
    void saveAndExistsWorkForAtcCollaborator() {
        final CustomerCollaborator collaborator = new CustomerCollaborator(
                "repo.atcc@tap.pt", "+351910000001", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Ops");

        repository.save(collaborator);

        assertTrue(repository.existsByEmailAndCustomer("repo.atcc@tap.pt", CustomerType.AIR_TRANSPORT_COMPANY, "TAP"));
    }

    @Test
    void duplicateInsertThrowsIllegalStateException() {
        final CustomerCollaborator collaborator = new CustomerCollaborator(
                "repo.dup@tap.pt", "+351910000002", CustomerType.AIR_TRANSPORT_COMPANY, "TAP", "Ops");

        repository.save(collaborator);
        assertThrows(IllegalStateException.class, () -> repository.save(collaborator));
    }
}