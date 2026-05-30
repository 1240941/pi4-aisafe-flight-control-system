package eapli.aicontrol.flightroutemanagement.repositories;

import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;

import java.util.Optional;

public interface FlightRouteRepository {

    boolean existsByRouteName(String routeName);

    Optional<FlightRoute> findByRouteName(String routeName);

    FlightRoute save(FlightRoute route);
}
