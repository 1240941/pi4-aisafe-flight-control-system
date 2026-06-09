package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public class InMemoryFlightRouteRepository implements FlightRouteRepository {

    private final Map<String, FlightRoute> routesByName = new LinkedHashMap<>();

    @Override
    public boolean existsByRouteName(final String routeName) {
        return routesByName.containsKey(normalizeRouteName(routeName));
    }

    @Override
    public Optional<FlightRoute> findByRouteName(final String routeName) {
        if (routeName == null || routeName.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(routesByName.get(normalizeRouteName(routeName)));
    }

    @Override
    public FlightRoute save(final FlightRoute route) {
        routesByName.put(normalizeRouteName(route.routeName()), route);
        return route;
    }

    void forEachRoute(final Consumer<FlightRoute> consumer) {
        routesByName.values().forEach(consumer);
    }

    private static String normalizeRouteName(final String routeName) {
        return routeName.trim().toUpperCase(Locale.ROOT);
    }
}
