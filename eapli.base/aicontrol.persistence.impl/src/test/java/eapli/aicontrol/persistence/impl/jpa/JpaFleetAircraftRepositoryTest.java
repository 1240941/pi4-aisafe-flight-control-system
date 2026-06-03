package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.persistence.impl.jpa.mapper.FleetAircraftMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JpaFleetAircraftRepositoryTest {

    private JpaEngineModelRepository engineModels;
    private JpaAircraftModelRepository aircraftModels;
    private JpaFleetAircraftRepository repository;

    @BeforeEach
    void setup() {
        engineModels = new JpaEngineModelRepository();
        aircraftModels = new JpaAircraftModelRepository();
        repository = new JpaFleetAircraftRepository();
        engineModels.deleteAllForTests();
        aircraftModels.deleteAllForTests();
        repository.deleteAllForTests();
        seed737();
    }

    @Test
    void saveListAndFindByRegistrationWork() {
        repository.save(new FleetAircraft("CS-FND", "AISafe", "737-800", "Boeing", 189,
                LocalDate.of(2012, 3, 3), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertTrue(repository.existsByRegistration("cs-fnd"));
        assertEquals(189, repository.listByCompany("AISafe").getFirst().maxPassengerSeats());
        assertTrue(repository.findByRegistrationAndCompany("CS-FND", "AISafe").isPresent());
    }

    @Test
    void hasPendingFlightsForReflectsOperationalFlightTable() {
        repository.save(new FleetAircraft("CS-PND", "AISafe", "737-800", "Boeing", 189,
                LocalDate.of(2015, 5, 5), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertFalse(repository.hasPendingFlightsFor("CS-PND", "AISafe"));
        repository.insertOperationalFlightForTests("CS-PND", "AISafe", JpaFleetAircraftRepository.FLIGHT_STATUS_PENDING);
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
