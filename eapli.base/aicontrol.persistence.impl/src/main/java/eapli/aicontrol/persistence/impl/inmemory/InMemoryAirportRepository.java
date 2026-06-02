package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InMemoryAirportRepository implements AirportRepository {

    private final List<Airport> airports = new ArrayList<>();

    @Override
    public boolean existsByIataCode(final String iataCode) {
        final String normalized = iataCode.trim().toLowerCase(Locale.ROOT);
        return airports.stream()
                .anyMatch(a -> a.iataCode().toLowerCase(Locale.ROOT).equals(normalized));
    }

    @Override
    public boolean existsByIcaoCode(final String icaoCode) {
        final String normalized = icaoCode.trim().toLowerCase(Locale.ROOT);
        return airports.stream()
                .anyMatch(a -> a.icaoCode().toLowerCase(Locale.ROOT).equals(normalized));
    }

    @Override
    public boolean existsByIataCodeAndIcaoCode(final String iataCode, final String icaoCode) {
        final String iata = iataCode.trim().toLowerCase(Locale.ROOT);
        final String icao = icaoCode.trim().toLowerCase(Locale.ROOT);
        return airports.stream()
                .anyMatch(a -> a.iataCode().toLowerCase(Locale.ROOT).equals(iata)
                        && a.icaoCode().toLowerCase(Locale.ROOT).equals(icao));
    }

    @Override
    public Airport save(final Airport airport) {
        airports.add(airport);
        return airport;
    }

    @Override
    public Iterable<Airport> findAll() {
        return List.copyOf(airports);
    }
}
