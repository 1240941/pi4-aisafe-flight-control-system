package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryFleetAircraftRepositoryTest {

    private InMemoryAircraftModelRepository aircraftModels;
    private InMemoryEngineModelRepository engineModels;
    private InMemoryFleetAircraftRepository repository;

    @BeforeEach
    void setup() {
        engineModels = new InMemoryEngineModelRepository();
        aircraftModels = new InMemoryAircraftModelRepository();
        repository = new InMemoryFleetAircraftRepository(aircraftModels);
        seed737();
    }

    @Test
    void listFiltersJoinAircraftModelForCapacity() {
        repository.save(new FleetAircraft("CS-TFX", "AISafe", "737-800", "Boeing", 189,
                LocalDate.of(2010, 1, 1), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertEquals(1, repository.listByCompany("AISafe").size());
        assertEquals(189, repository.listByCompany("AISafe").getFirst().maxPassengerSeats());
        assertEquals(1, repository.listByCompanyAndCapacity("AISafe", 189).size());
    }

    @Test
    void hasPendingFlightsForReflectsOperationalFlights() {
        repository.save(new FleetAircraft("CS-PND", "AISafe", "737-800", "Boeing", 189,
                LocalDate.of(2015, 5, 5), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertFalse(repository.hasPendingFlightsFor("CS-PND", "AISafe"));
        repository.insertOperationalFlightForTests("CS-PND", "AISafe", InMemoryFleetAircraftRepository.FLIGHT_STATUS_PENDING);
        assertTrue(repository.hasPendingFlightsFor("CS-PND", "AISafe"));
    }

    private void seed737() {
        engineModels.save(new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86));
        aircraftModels.save(new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International"))));
    }
}
