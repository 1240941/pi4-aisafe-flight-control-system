package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;

class JpaEngineModelRepositoryTest {

    private JpaEngineModelRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaEngineModelRepository();
        repository.deleteAllForTests();
    }

    @Test
    void saveExistsFindByAndFindAllWork() {
        final EngineModel model = new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86);

        assertFalse(repository.existsByNameAndManufacturer("CFM56-7B", "CFM International"));
        final EngineModel saved = repository.save(model);

        assertEquals("CFM56-7B", saved.name());
        assertTrue(repository.existsByNameAndManufacturer("cfm56-7b", "cfm international"));
        assertTrue(repository.findByNameAndManufacturer("CFM56-7B", "CFM International").isPresent());
        assertEquals(0.86, repository.findByNameAndManufacturer("CFM56-7B", "CFM International")
                .orElseThrow().efficiency());
        assertTrue(StreamSupport.stream(repository.findAll().spliterator(), false)
                .anyMatch(m -> m.name().equals("CFM56-7B") && m.manufacturerName().equals("CFM International")));
    }
}
