package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2EngineModelRepositoryTest {
    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    private final H2EngineModelRepository repository = new H2EngineModelRepository();

    @BeforeEach
    void cleanupTable() throws Exception {
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from ENGINE_MODEL");
        }
    }

    @Test
    void saveExistsAndFindAllWork() {
        final EngineModel model = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);

        assertFalse(repository.existsByNameAndManufacturer("CFM56-7B", "CFM International"));
        final EngineModel saved = repository.save(model);
        assertSame(model, saved);
        assertTrue(repository.existsByNameAndManufacturer("cfm56-7b", "cfm international"));
        assertTrue(repository.findByNameAndManufacturer("CFM56-7B", "CFM International").isPresent());
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(m -> m.name().equals("CFM56-7B") && m.manufacturerName().equals("CFM International")));
    }

    @Test
    void duplicatePrimaryKeyThrows() {
        final EngineModel model = new EngineModel("PT6A-34", "Pratt & Whitney", EngineType.TURBOPROP,
                560.0, "Jet A", 0.78);
        repository.save(model);
        assertThrows(IllegalStateException.class, () -> repository.save(model));
    }
}
