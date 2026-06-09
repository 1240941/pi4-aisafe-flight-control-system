package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.pilotmanagement.domain.Pilot;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class InMemoryMonthlyStatisticsRepository implements MonthlyStatisticsRepository {

    private final InMemoryFlightPlanRepository flightPlans;
    private final InMemoryPilotRepository pilots;
    private final InMemoryFlightRouteRepository flightRoutes;
    private final InMemoryAirportRepository airports;

    public InMemoryMonthlyStatisticsRepository(final InMemoryFlightPlanRepository flightPlans,
                                               final InMemoryPilotRepository pilots,
                                               final InMemoryFlightRouteRepository flightRoutes,
                                               final InMemoryAirportRepository airports) {
        this.flightPlans = flightPlans;
        this.pilots = pilots;
        this.flightRoutes = flightRoutes;
        this.airports = airports;
    }

    @Override
    public Map<PlanStatus, Long> countRegisteredPlansByStatusInPeriod(final String areaCode,
                                                                     final int year,
                                                                     final int month) {
        requireAreaCode(areaCode);
        final Set<String> routeNames = routeNamesInArea(areaCode);
        final Map<PlanStatus, Long> counts = emptyPlanStatusMap();
        flightPlans.forEachRegisteredPlan(plan -> {
            if (routeNames.contains(normalizeRouteName(plan.routeName()))
                    && inPeriod(plan, year, month)) {
                counts.merge(plan.status(), 1L, Long::sum);
            }
        });
        return counts;
    }

    @Override
    public long countDeparturesInPeriod(final String areaCode, final int year, final int month) {
        requireAreaCode(areaCode);
        final Set<String> routeNames = routeNamesInArea(areaCode);
        final long[] total = {0L};
        flightPlans.forEachRegisteredPlan(plan -> {
            if (routeNames.contains(normalizeRouteName(plan.routeName()))
                    && inPeriod(plan, year, month)) {
                total[0]++;
            }
        });
        return total[0];
    }

    @Override
    public Map<PilotStatus, Long> countPilotsByRosterStatus(final String areaCode) {
        requireAreaCode(areaCode);
        final Map<PilotStatus, Long> counts = emptyPilotStatusMap();
        pilots.forEachPilot(pilot -> counts.merge(pilot.pilotStatus(), 1L, Long::sum));
        return counts;
    }

    @Override
    public long countActiveRoutes(final String areaCode) {
        requireAreaCode(areaCode);
        final Set<String> routeNames = routeNamesInArea(areaCode);
        final long[] total = {0L};
        flightRoutes.forEachRoute(route -> {
            if (route.status() == RouteStatus.ACTIVE
                    && routeNames.contains(normalizeRouteName(route.routeName()))) {
                total[0]++;
            }
        });
        return total[0];
    }

    private Set<String> routeNamesInArea(final String areaCode) {
        final String normalizedArea = areaCode.trim();
        final Set<String> iataInArea = new HashSet<>();
        for (final Airport airport : airports.findAll()) {
            if (airport.airControlAreaId().equalsIgnoreCase(normalizedArea)) {
                iataInArea.add(airport.iataCode().toUpperCase(Locale.ROOT));
            }
        }

        final Set<String> routeNames = new HashSet<>();
        flightRoutes.forEachRoute(route -> {
            if (routeInArea(route, iataInArea)) {
                routeNames.add(normalizeRouteName(route.routeName()));
            }
        });
        return routeNames;
    }

    private static boolean routeInArea(final FlightRoute route, final Set<String> iataInArea) {
        return iataInArea.contains(route.departureIata().toUpperCase(Locale.ROOT))
                || iataInArea.contains(route.arrivalIata().toUpperCase(Locale.ROOT));
    }

    private static void requireAreaCode(final String areaCode) {
        if (areaCode == null || areaCode.isBlank()) {
            throw new IllegalArgumentException("area code is required");
        }
    }

    private static String normalizeRouteName(final String routeName) {
        return routeName.trim().toUpperCase(Locale.ROOT);
    }

    private static boolean inPeriod(final FlightPlan plan, final int year, final int month) {
        final var departure = plan.departureDateTime();
        return departure.getYear() == year && departure.getMonthValue() == month;
    }

    private static Map<PlanStatus, Long> emptyPlanStatusMap() {
        final Map<PlanStatus, Long> map = new EnumMap<>(PlanStatus.class);
        for (final PlanStatus status : PlanStatus.values()) {
            map.put(status, 0L);
        }
        return map;
    }

    private static Map<PilotStatus, Long> emptyPilotStatusMap() {
        final Map<PilotStatus, Long> map = new EnumMap<>(PilotStatus.class);
        for (final PilotStatus status : PilotStatus.values()) {
            map.put(status, 0L);
        }
        return map;
    }
}
