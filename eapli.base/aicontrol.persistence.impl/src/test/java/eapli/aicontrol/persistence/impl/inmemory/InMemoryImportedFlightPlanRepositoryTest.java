package eapli.aicontrol.persistence.impl.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryImportedFlightPlanRepositoryTest {

    private InMemoryFlightPlanRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryFlightPlanRepository();
    }

    @Test
    void saveFindExistsAndKnownIdsWork() {
        final var plan = new eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan(
                "F001", "COMMERCIAL", 2, "LIS", "OPO", Optional.of("plan.flight"));

        assertFalse(repository.existsByFlightId("F001"));
        repository.save(plan);
        assertTrue(repository.existsByFlightId("f001"));
        assertEquals(plan, repository.findByFlightId("F001").orElseThrow());
        assertTrue(repository.knownFlightIds().contains("F001"));
    }
}
