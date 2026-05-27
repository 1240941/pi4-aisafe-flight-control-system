package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * US121 — validates a flight plan file against the Core Flight DSL (US120 pipeline)
 * and stores it when validation succeeds.
 */
public class ImportFlightPlanService {

    private final FlightPlanRepository repository;

    public ImportFlightPlanService(final FlightPlanRepository repository) {
        this.repository = repository;
    }

    public FlightPlanImportResult importFromPath(final Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("File path is required");
        }
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("File not found: " + path);
        }

        final FlightPlanImportResult result =
                FlightPlanImportService.importFromPath(path, repository.knownFlightIds());
        if (result.ok()) {
            result.plan().ifPresent(plan -> repository.save(
                    ImportedFlightPlan.fromModel(plan, Optional.of(path.toString()))));
        }
        return result;
    }
}
