package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.pilotmanagement.domain.CertifiedAircraftModelNames;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryMonthlyStatisticsRepositoryTest {

    private static final String AREA = "PT_NORTH";

    private InMemoryFlightPlanRepository flightPlans;
    private InMemoryPilotRepository pilots;
    private InMemoryFlightRouteRepository flightRoutes;
    private InMemoryAirportRepository airports;
    private InMemoryMonthlyStatisticsRepository repository;

    @BeforeEach
    void setUp() {
        flightPlans = new InMemoryFlightPlanRepository();
        pilots = new InMemoryPilotRepository();
        flightRoutes = new InMemoryFlightRouteRepository();
        airports = new InMemoryAirportRepository();
        repository = new InMemoryMonthlyStatisticsRepository(flightPlans, pilots, flightRoutes, airports);

        airports.save(new Airport("Porto", "Porto", "OPO", "LPPR",
                new AirportCoordinates(41.2, -8.6), 69, AREA));
        airports.save(new Airport("Viseu", "Viseu", "VSE", "LPVZ",
                new AirportCoordinates(40.7, -7.9), 644, AREA));
        airports.save(new Airport("Lisbon", "Lisbon", "LIS", "LPPT",
                new AirportCoordinates(38.8, -9.1), 114, "PT_SOUTH"));
    }

    @Test
    void aggregatesRegisteredPlansPilotsAndRoutesForArea() {
        flightPlans.saveRegistered(new FlightPlan(
                "AI1121", "AI101", "CS-AIS01",
                LocalDateTime.of(2026, 6, 10, 14, 0), 3500,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
        flightPlans.saveRegistered(new FlightPlan(
                "AI1122", "AI101", "CS-AIS01",
                LocalDateTime.of(2026, 6, 20, 16, 0), 3600,
                "pilot@aisafe.com", PlanStatus.VALIDATED, PlanTestStatus.NOT_TESTED));
        flightPlans.saveRegistered(new FlightPlan(
                "AI1123", "AI101", "CS-AIS01",
                LocalDateTime.of(2026, 7, 1, 10, 0), 3400,
                "pilot@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));

        pilots.save(new Pilot(
                new UserEmail("pilot@aisafe.com"),
                "Pilot",
                new PhoneNumber("912345678"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AISafe",
                "Captain",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.ACTIVE));
        pilots.save(new Pilot(
                new UserEmail("inactive@aisafe.com"),
                "Inactive",
                new PhoneNumber("912345679"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusYears(1)),
                UserStatus.ACTIVE,
                "AISafe",
                "First Officer",
                new CertifiedAircraftModelNames(List.of("A320")),
                PilotStatus.INACTIVE));

        flightRoutes.save(new FlightRoute("AI101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ"));
        flightRoutes.save(new FlightRoute("AI102", "AISafe", "LIS", "LPPT", "OPO", "LPPR",
                RouteStatus.SUSPENDED, null));

        assertEquals(2L, repository.countDeparturesInPeriod(AREA, 2026, 6));
        assertEquals(1L, repository.countRegisteredPlansByStatusInPeriod(AREA, 2026, 6).get(PlanStatus.DRAFT));
        assertEquals(1L, repository.countRegisteredPlansByStatusInPeriod(AREA, 2026, 6).get(PlanStatus.VALIDATED));
        assertEquals(1L, repository.countPilotsByRosterStatus(AREA).get(PilotStatus.ACTIVE));
        assertEquals(1L, repository.countPilotsByRosterStatus(AREA).get(PilotStatus.INACTIVE));
        assertEquals(1L, repository.countActiveRoutes(AREA));
    }

    @Test
    void rejectsBlankAreaCode() {
        assertThrows(IllegalArgumentException.class,
                () -> repository.countActiveRoutes(" "));
    }

    @Test
    void returnsZeroWhenNoRoutesMatchArea() {
        airports.save(new Airport("Funchal", "Funchal", "FNC", "LPMA",
                new AirportCoordinates(32.7, -16.8), 58, "PT_SOUTH"));
        flightRoutes.save(new FlightRoute("AI201", "AISafe", "LIS", "LPPT", "FNC", "LPMA"));

        assertEquals(0L, repository.countActiveRoutes(AREA));
        assertEquals(0L, repository.countDeparturesInPeriod(AREA, 2026, 6));
    }
}
