package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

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

    @Override
    public boolean existsRegisteredDepartureStrictlyAfter(final String routeName, final java.time.LocalDate afterDate) {
        if (routeName == null || routeName.isBlank() || afterDate == null) {
            return false;
        }
        final String normalizedRoute = routeName.trim().toUpperCase(Locale.ROOT);
        return registeredByDesignator.values().stream()
                .anyMatch(plan -> normalizedRoute.equals(plan.routeName().trim().toUpperCase(Locale.ROOT))
                        && plan.departureDateTime().toLocalDate().isAfter(afterDate));
    }

    void clearRegisteredForTests() {
        registeredByDesignator.clear();
    }

    void forEachRegisteredPlan(final Consumer<FlightPlan> consumer) {
        registeredByDesignator.values().forEach(consumer);
    }

    @Override
    public boolean existsAssignedToPilotEmail(final String pilotEmail) {
        if (pilotEmail == null || pilotEmail.isBlank()) {
            return false;
        }
        final String normalized = pilotEmail.trim().toLowerCase(Locale.ROOT);
        return registeredByDesignator.values().stream()
                .anyMatch(plan -> plan.pilotEmail().toLowerCase(Locale.ROOT).equals(normalized));
    }

    @Override
    public Optional<FlightPlan> findRegisteredByFlightDesignator(final String flightDesignator) {
        if (flightDesignator == null || flightDesignator.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(registeredByDesignator.get(normalizeDesignator(flightDesignator)));
    }

    @Override
    public List<FlightPlan> findAllRegistered() {
        return registeredByDesignator.values().stream()
                .sorted(Comparator.comparing(FlightPlan::flightDesignator, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public List<ImportedFlightPlan> findAllImported() {
        return importedByFlightId.values().stream()
                .sorted(Comparator.comparing(ImportedFlightPlan::flightId, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static String normalizeFlightId(final String flightId) {
        return flightId.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizeDesignator(final String flightDesignator) {
        return flightDesignator.trim().toLowerCase(Locale.ROOT);
    }
}
