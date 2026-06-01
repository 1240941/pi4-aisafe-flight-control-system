import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportService;

import java.nio.file.Path;

/**
 * Validates a Core Flight DSL file via the US121 import pipeline (same as {@link pt.isep.sem4pi.coreflightdsl.CoreFlightDslCli}).
 */
public final class Main {

    private Main() {
    }

    public static void main(final String[] args) throws Exception {
        if (args.length < 1 || args[0].isBlank()) {
            System.err.println("Usage: Main <path-to-.flight-file>");
            System.exit(2);
        }
        final Path path = Path.of(args[0].trim());
        final FlightPlanImportResult result = FlightPlanImportService.importFromPath(path);
        if (result.ok()) {
            result.plan().ifPresent(p -> System.out.println("OK: flight " + p.flightId()));
            System.exit(0);
        }
        result.issues().forEach(i -> System.out.println(i));
        System.exit(1);
    }
}
