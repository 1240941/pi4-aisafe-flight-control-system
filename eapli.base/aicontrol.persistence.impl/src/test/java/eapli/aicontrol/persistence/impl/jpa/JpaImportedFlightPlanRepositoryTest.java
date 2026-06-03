package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JpaImportedFlightPlanRepositoryTest {

    private JpaFlightPlanRepository repository;

    @BeforeEach
    void setup() {
        repository = new JpaFlightPlanRepository();
        repository.deleteImportedForTests();
    }

    @Test
    void saveFindExistsAndKnownIdsWork() {
        final ImportedFlightPlan plan = new ImportedFlightPlan(
                "F-JPA", "COMMERCIAL", 1, "LIS", "OPO", Optional.empty());

        assertFalse(repository.existsByFlightId("F-JPA"));
        repository.save(plan);
        assertTrue(repository.existsByFlightId("f-jpa"));
        assertEquals(plan.flightId(), repository.findByFlightId("F-JPA").orElseThrow().flightId());
        assertTrue(repository.knownFlightIds().contains("F-JPA"));
    }
}
