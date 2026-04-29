package eapli.aicontrol.airportmanagement.repositories;

import eapli.aicontrol.airportmanagement.domain.Airport;

public interface AirportRepository {
    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);

    Airport save(Airport airport);

    Iterable<Airport> findAll();
}
