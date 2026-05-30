package eapli.aicontrol.flightroutemanagement.repositories;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;

public interface FlightRouteRepository {

    boolean existsByRouteName(String routeName);

    FlightRoute save(FlightRoute route);
}
