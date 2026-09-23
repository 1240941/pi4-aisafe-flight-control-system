package pt.isep.sem4pi.coreflightdsl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * Optional CLI for validating a Core Flight DSL file (integration with EAPLI is out of LPROG scope, §3.4.6).
 */
public final class CoreFlightDslCli {

    public static void main(final String[] args) throws Exception {
        final Path path = resolvePath(args);
        if (path == null) {
            System.exit(2);
        }
        final FlightPlanImportResult result = FlightPlanImportService.importFromPath(path);
        if (result.ok()) {
            result.plan().ifPresent(p -> System.out.println("OK: flight " + p.flightId()));
            System.exit(0);
        }
        result.issues().forEach(i -> System.out.println(i.toString()));
        System.exit(1);
    }

    /**
     * Uses the first non-blank command-line argument, otherwise reads a path from standard input.
     */
    private static Path resolvePath(final String[] args) {
        if (args.length >= 1 && !args[0].isBlank()) {
            return Path.of(args[0].trim());
        }
        System.out.print("Enter path to flight file: ");
        System.out.flush();
        final String line;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            line = in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if (line == null || line.isBlank()) {
            System.err.println("No path given. Usage: CoreFlightDslCli <path-to-flight-file>");
            return null;
        }
        return Path.of(line.trim());
    }

    private CoreFlightDslCli() {
    }
}
