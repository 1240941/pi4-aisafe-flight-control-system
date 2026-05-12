package eapli.aicontrol.persistence.impl.h2;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.enginemodelmanagement.domain.EngineModel;
import eapli.aicontrol.enginemodelmanagement.domain.EngineType;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class H2FleetAircraftRepositoryTest {

    private static final String JDBC_URL = "jdbc:h2:~/eapliaicontrol";
    private static final String JDBC_USER = "sa";
    private static final String JDBC_PASSWORD = "";

    @BeforeEach
    void cleanup() throws Exception {
        new H2EngineModelRepository();
        new H2AircraftModelRepository();
        new H2FleetAircraftRepository();
        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("delete from OPERATIONAL_FLIGHT");
            stmt.execute("delete from FLEET_AIRCRAFT");
            stmt.execute("delete from AIRCRAFT_MODEL_CERTIFIED_ENGINE");
            stmt.execute("delete from AIRCRAFT_MODEL");
            stmt.execute("delete from ENGINE_MODEL");
        }
    }

    @Test
    void listFiltersJoinAircraftModelForCapacity() {
        final H2EngineModelRepository engineRepository = new H2EngineModelRepository();
        final H2AircraftModelRepository aircraftRepository = new H2AircraftModelRepository();
        engineRepository.save(new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86));
        aircraftRepository.save(new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International"))));

        final H2FleetAircraftRepository fleetRepo = new H2FleetAircraftRepository();
        fleetRepo.save(new FleetAircraft("CS-TFX", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.of(2010, 1, 1), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertEquals(1, fleetRepo.listByCompany("ALSafe").size());
        assertEquals(189, fleetRepo.listByCompany("ALSafe").getFirst().maxPassengerSeats());
        assertEquals(1, fleetRepo.listByCompanyAndCapacity("ALSafe", 189).size());
        assertEquals(1, fleetRepo.listByCompanyAndModel("ALSafe", "737-800").size());
        assertEquals(1, fleetRepo.listByCompanyAndMaker("ALSafe", "Boeing").size());
    }

    @Test
    void listByAgeUsesWholeYearsAgainstToday() {
        final H2EngineModelRepository engineRepository = new H2EngineModelRepository();
        final H2AircraftModelRepository aircraftRepository = new H2AircraftModelRepository();
        engineRepository.save(new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86));
        aircraftRepository.save(new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International"))));

        final H2FleetAircraftRepository fleetRepo = new H2FleetAircraftRepository();
        fleetRepo.save(new FleetAircraft("CS-NEW", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.now(), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertEquals(1, fleetRepo.listByCompanyAndAgeYears("ALSafe", 0).size());
    }

    @Test
    void findByRegistrationAndCompanyReturnsRowWhenPresent() {
        seed737Alsafe();
        final H2FleetAircraftRepository fleetRepo = new H2FleetAircraftRepository();
        fleetRepo.save(new FleetAircraft("CS-FND", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.of(2012, 3, 3), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertTrue(fleetRepo.findByRegistrationAndCompany("cs-fnd", "alsafe").isPresent());
        assertEquals(OperationalStatus.ACTIVE,
                fleetRepo.findByRegistrationAndCompany("CS-FND", "ALSafe").orElseThrow().operationalStatus());
    }

    @Test
    void hasPendingFlightsForReflectsOperationalFlightTable() throws Exception {
        seed737Alsafe();
        final H2FleetAircraftRepository fleetRepo = new H2FleetAircraftRepository();
        fleetRepo.save(new FleetAircraft("CS-PND", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.of(2015, 5, 5), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));

        assertFalse(fleetRepo.hasPendingFlightsFor("CS-PND", "ALSafe"));

        try (Connection conn = DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
             PreparedStatement ps = conn.prepareStatement(
                     "insert into OPERATIONAL_FLIGHT(registration, company_name, status) values (?,?,?)")) {
            ps.setString(1, "CS-PND");
            ps.setString(2, "ALSafe");
            ps.setString(3, H2FleetAircraftRepository.FLIGHT_STATUS_PENDING);
            ps.executeUpdate();
        }

        assertTrue(fleetRepo.hasPendingFlightsFor("CS-PND", "ALSafe"));
    }

    @Test
    void existsByRegistrationIsCaseInsensitive() {
        seed737Alsafe();
        final H2FleetAircraftRepository fleetRepo = new H2FleetAircraftRepository();
        assertFalse(fleetRepo.existsByRegistration("cs-uniq"));
        fleetRepo.save(new FleetAircraft("CS-UNIQ", "ALSafe", "737-800", "Boeing", 189,
                LocalDate.of(2011, 1, 1), OperationalStatus.ACTIVE,
                "PT", "CFM56-7B", "CFM International", 189, 0, 0));
        assertTrue(fleetRepo.existsByRegistration("cs-uniq"));
    }

    private void seed737Alsafe() {
        final H2EngineModelRepository engineRepository = new H2EngineModelRepository();
        final H2AircraftModelRepository aircraftRepository = new H2AircraftModelRepository();
        engineRepository.save(new EngineModel("CFM56-7B", "CFM International", EngineType.TURBOFAN,
                121.4, "Jet A-1", 0.86));
        aircraftRepository.save(new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                189, 26_020, 5_765, 41_413, 79_015, 66_361,
                0.78, 0.03, 124.6, 12_500, 850,
                List.of(new CertifiedEngineReference("CFM56-7B", "CFM International"))));
    }
}
