package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAircraftModelRepositoryTest {

    private InMemoryAircraftModelRepository repository;

    @BeforeEach
    void setup() {
        repository = new InMemoryAircraftModelRepository();
    }

    @Test
    void saveFindByNameAndManufacturerAndOfIdentityWork() {
        final AircraftModel model = new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International")));

        assertSame(model, repository.save(model));

        final Optional<AircraftModel> found = repository.findByNameAndManufacturer("737-800", "Boeing");
        assertTrue(found.isPresent());
        assertEquals(1, found.get().certifiedEngines().size());

        final Optional<AircraftModel> byNameOnly = repository.ofIdentity("737-800");
        assertTrue(byNameOnly.isPresent());
        assertEquals("Boeing", byNameOnly.get().manufacturerName());
    }
}
