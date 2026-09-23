package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImportFlightPlanServiceTest {

    private FlightPlanRepository repository;
    private ImportFlightPlanService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryFlightPlanRepository();
        service = new ImportFlightPlanService(repository);
    }

    @Test
    void validFileIsStoredAfterImport() throws Exception {
        final Path file = Files.createTempFile("plan", ".flight");
        Files.writeString(file, minimalValidPlan());

        final FlightPlanImportResult result = service.importFromPath(file);
        assertTrue(result.ok(), () -> result.issues().toString());
        assertTrue(repository.existsByFlightId("UX1144"));
        assertEquals("UX1144", repository.findByFlightId("UX1144").orElseThrow().flightId());
    }

    @Test
    void invalidFileIsNotStored() throws Exception {
        final Path file = Files.createTempFile("bad", ".flight");
        Files.writeString(file, "flight BROKEN regular { leg {");

        final FlightPlanImportResult result = service.importFromPath(file);
        assertFalse(result.ok());
        assertTrue(repository.knownFlightIds().isEmpty());
    }

    @Test
    void duplicateFlightIdIsRejected() throws Exception {
        final String plan = minimalValidPlan();
        final Path first = Files.createTempFile("plan1", ".flight");
        final Path second = Files.createTempFile("plan2", ".flight");
        Files.writeString(first, plan);
        Files.writeString(second, plan);

        assertTrue(service.importFromPath(first).ok());
        final FlightPlanImportResult duplicate = service.importFromPath(second);
        assertFalse(duplicate.ok());
        assertTrue(duplicate.issues().stream().anyMatch(i -> i.message().contains("not unique")));
    }

    @Test
    void rejectMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> service.importFromPath(Path.of("does-not-exist.flight")));
    }

    private static String minimalValidPlan() {
        return """
                flight UX1144 regular {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                }
                """;
    }

    private static final class InMemoryFlightPlanRepository implements FlightPlanRepository {

        private final Map<String, ImportedFlightPlan> plans = new LinkedHashMap<>();

        @Override
        public boolean existsByFlightId(final String flightId) {
            return plans.containsKey(flightId.trim());
        }

        @Override
        public ImportedFlightPlan save(final ImportedFlightPlan plan) {
            plans.put(plan.flightId(), plan);
            return plan;
        }

        @Override
        public Optional<ImportedFlightPlan> findByFlightId(final String flightId) {
            return Optional.ofNullable(plans.get(flightId.trim()));
        }

        @Override
        public Set<String> knownFlightIds() {
            return Set.copyOf(plans.keySet());
        }

        @Override
        public boolean existsByFlightDesignator(final String flightDesignator) {
            return false;
        }

        @Override
        public FlightPlan saveRegistered(final FlightPlan plan) {
            throw new UnsupportedOperationException("not used in import tests");
        }

        @Override
        public boolean existsRegisteredDepartureStrictlyAfter(final String routeName, final java.time.LocalDate afterDate) {
            return false;
        }

        @Override
        public boolean existsAssignedToPilotEmail(final String pilotEmail) {
            return false;
        }

        @Override
        public Optional<FlightPlan> findRegisteredByFlightDesignator(final String flightDesignator) {
            return Optional.empty();
        }

        @Override
        public java.util.List<FlightPlan> findAllRegistered() {
            return java.util.List.of();
        }

        @Override
        public java.util.List<ImportedFlightPlan> findAllImported() {
            return java.util.List.copyOf(plans.values());
        }
    }
}
