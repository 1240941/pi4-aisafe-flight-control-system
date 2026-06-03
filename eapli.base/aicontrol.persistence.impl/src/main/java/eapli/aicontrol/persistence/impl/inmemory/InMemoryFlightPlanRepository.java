package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class InMemoryFlightPlanRepository implements FlightPlanRepository {

    private final Map<String, ImportedFlightPlan> importedByFlightId = new LinkedHashMap<>();
    private final Map<String, FlightPlan> registeredByDesignator = new LinkedHashMap<>();

    @Override
    public boolean existsByFlightId(final String flightId) {
        return importedByFlightId.containsKey(normalizeFlightId(flightId));
    }

    @Override
    public ImportedFlightPlan save(final ImportedFlightPlan plan) {
        importedByFlightId.put(normalizeFlightId(plan.flightId()), plan);
        return plan;
    }

    @Override
    public Optional<ImportedFlightPlan> findByFlightId(final String flightId) {
        if (flightId == null || flightId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(importedByFlightId.get(normalizeFlightId(flightId)));
    }

    @Override
    public Set<String> knownFlightIds() {
        final Set<String> ids = new LinkedHashSet<>();
        importedByFlightId.values().stream()
                .map(ImportedFlightPlan::flightId)
                .sorted()
                .forEach(ids::add);
        return ids;
    }

    @Override
    public boolean existsByFlightDesignator(final String flightDesignator) {
        return registeredByDesignator.containsKey(normalizeDesignator(flightDesignator));
    }

    @Override
    public FlightPlan saveRegistered(final FlightPlan plan) {
        registeredByDesignator.put(normalizeDesignator(plan.flightDesignator()), plan);
        return plan;
    }

    private static String normalizeFlightId(final String flightId) {
        return flightId.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeDesignator(final String flightDesignator) {
        return flightDesignator.trim().toLowerCase(Locale.ROOT);
    }
}
