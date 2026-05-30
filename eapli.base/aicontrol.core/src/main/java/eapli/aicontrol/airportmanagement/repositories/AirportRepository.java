package eapli.aicontrol.airportmanagement.repositories;

import eapli.aicontrol.airportmanagement.domain.Airport;

public interface AirportRepository {
    boolean existsByIataCode(String iataCode);

    boolean existsByIcaoCode(String icaoCode);

    /**
     * Returns true when a single airport is registered with the given IATA and ICAO codes (US073).
     */
    boolean existsByIataCodeAndIcaoCode(String iataCode, String icaoCode);

    Airport save(Airport airport);

    Iterable<Airport> findAll();
}
