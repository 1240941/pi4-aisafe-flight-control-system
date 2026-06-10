package eapli.aicontrol.reporting.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryAirControlAreaRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryAirportRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryFlightPlanRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryFlightRouteRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryMonthlyStatisticsRepository;
import eapli.aicontrol.persistence.impl.inmemory.InMemoryPilotRepository;
import eapli.aicontrol.reporting.infrastructure.FileSystemSimulationReportReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GenerateMonthlyStatisticsReportServiceIntegrationTest {

    private static final String AREA = "PT_NORTH";

    private GenerateMonthlyStatisticsReportService service;

    @BeforeEach
    void setUp(@TempDir final Path reportsRoot) {
        final InMemoryFlightPlanRepository flightPlans = new InMemoryFlightPlanRepository();
        final InMemoryPilotRepository pilots = new InMemoryPilotRepository();
        final InMemoryFlightRouteRepository flightRoutes = new InMemoryFlightRouteRepository();
        final InMemoryAirportRepository airports = new InMemoryAirportRepository();
        final InMemoryAirControlAreaRepository areas = new InMemoryAirControlAreaRepository();

        areas.save(new AirControlArea(AREA, 40.0, -10.0, 42.0, -8.0));
        airports.save(new Airport("Porto", "Porto", "OPO", "LPPR",
                new AirportCoordinates(41.2, -8.6), 69, AREA));
        airports.save(new Airport("Viseu", "Viseu", "VSE", "LPVZ",
                new AirportCoordinates(40.7, -7.9), 644, AREA));
        flightRoutes.save(new FlightRoute("AI101", "AISafe", "OPO", "LPPR", "VSE", "LPVZ"));
        flightPlans.saveRegistered(new FlightPlan(
                "AI112-INT",
                "AI101",
                "CS-AIS01",
                LocalDateTime.of(2026, 6, 12, 10, 0),
                3000,
                "pilot@aisafe.com",
                PlanStatus.DRAFT,
                PlanTestStatus.NOT_TESTED));

        final InMemoryMonthlyStatisticsRepository statistics =
                new InMemoryMonthlyStatisticsRepository(flightPlans, pilots, flightRoutes, airports);

        service = new GenerateMonthlyStatisticsReportService(
                statistics,
                new FileSystemSimulationReportReader(reportsRoot),
                areas);
    }

    @Test
    void generateProducesConsoleReportForArea() {
        final String output = service.generate(AREA, 2026, 6, "fco@aicontrol.local");

        assertTrue(output.contains("MONTHLY_STATISTICS"));
        assertTrue(output.contains("2026-06"));
        assertTrue(output.contains(AREA));
        assertTrue(output.contains("fco@aicontrol.local"));
        assertTrue(output.contains("Registered flight plans"));
        assertTrue(output.contains("Simulation violations"));
    }
}
