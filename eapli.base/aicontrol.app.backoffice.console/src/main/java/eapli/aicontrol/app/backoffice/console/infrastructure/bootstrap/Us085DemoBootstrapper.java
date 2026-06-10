package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.fleetmanagement.application.FleetAircraftRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.application.ImportFlightPlanService;
import eapli.aicontrol.flightplanmanagement.application.RegisterFlightPlanService;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

/**
 * US085 demo — pre-imported DSL plan and registered flight plan ready for validation.
 * Requires {@link UserBootstrapper} (pilot), {@link FleetBootstrapper}, {@link FlightRouteBootstrapper},
 * and {@link WeatherDataBootstrapper} (PT_CENTER on departure day).
 */
public class Us085DemoBootstrapper {

    /** Login: {@value} / Password1 */
    public static final String DEMO_PILOT_EMAIL = "pilot.testeus@aisafe.com";

    public static final String DEMO_DESIGNATOR = "DEMO01";
    private static final String DEMO_ROUTE = "AI101";
    private static final String DEMO_AIRCRAFT = "CS-AIS01";
    private static final LocalDateTime DEMO_DEPARTURE = LocalDateTime.of(2026, 6, 15, 14, 0);
    private static final double DEMO_FUEL_KG = 4200.0;

    private static final String FLIGHT_RESOURCE = "/bootstrap/us085-demo.flight";

    public boolean execute() {
        final FlightPlanRepository flightPlanRepository = FlightPlanRepositoryProvider.get();
        try {
            if (flightPlanRepository.findRegisteredByFlightDesignator(DEMO_DESIGNATOR).isPresent()) {
                return true;
            }

            final ImportFlightPlanService importService = new ImportFlightPlanService(flightPlanRepository);
            final RegisterFlightPlanService registerService = new RegisterFlightPlanService(
                    flightPlanRepository,
                    FlightRouteRepositoryProvider.get(),
                    FleetAircraftRepositoryProvider.get(),
                    DomainUserRepositoryProvider.get());

            if (flightPlanRepository.findByFlightId(DEMO_DESIGNATOR).isEmpty()) {
                importDemoFlightPlan(importService);
            }

            registerService.registerFlightPlan(
                    DEMO_ROUTE,
                    DEMO_DESIGNATOR,
                    DEMO_AIRCRAFT,
                    DEMO_DEPARTURE,
                    DEMO_FUEL_KG,
                    DEMO_PILOT_EMAIL);

            System.out.println("US085 demo ready: designator " + DEMO_DESIGNATOR
                    + " (login " + DEMO_PILOT_EMAIL + " / Password1).");
            return true;
        } catch (final IllegalArgumentException ex) {
            System.err.println("US085 demo bootstrap failed: " + ex.getMessage());
            return false;
        } catch (final Exception ex) {
            System.err.println("US085 demo bootstrap failed: " + ex.getMessage());
            ex.printStackTrace(System.err);
            return false;
        }
    }

    private void importDemoFlightPlan(final ImportFlightPlanService importService) throws IOException {
        final Path demoFile = materializeFlightFile();
        final FlightPlanImportResult result = importService.importFromPath(demoFile);
        if (!result.ok()) {
            throw new IllegalStateException("US085 demo flight import failed: " + result.issues());
        }
    }

    private Path materializeFlightFile() throws IOException {
        try (InputStream in = Us085DemoBootstrapper.class.getResourceAsStream(FLIGHT_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + FLIGHT_RESOURCE);
            }
            final Path dir = Path.of(System.getProperty("java.io.tmpdir"), "aicontrol-demo");
            Files.createDirectories(dir);
            final Path target = dir.resolve("us085-demo.flight");
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        }
    }
}
