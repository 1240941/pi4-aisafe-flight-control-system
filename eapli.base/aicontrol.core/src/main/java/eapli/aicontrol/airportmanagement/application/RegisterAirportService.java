package eapli.aicontrol.airportmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;

public class RegisterAirportService {

    private final AirportRepository airportRepository;
    private final AirControlAreaRepository airControlAreaRepository;

    public RegisterAirportService(
            final AirportRepository airportRepository,
            final AirControlAreaRepository airControlAreaRepository) {

        this.airportRepository = airportRepository;
        this.airControlAreaRepository = airControlAreaRepository;
    }

    public Airport registerAirport(
            final String name,
            final String town,
            final String iataCode,
            final String icaoCode,
            final AirportCoordinates coordinates,
            final double altitude,
            final String airControlAreaId,
            final String countryId) {

        final String normalizedIata = normalizeRequired(iataCode, "iataCode").toUpperCase();
        final String normalizedIcao = normalizeRequired(icaoCode, "icaoCode").toUpperCase();
        final String normalizedAreaCode = normalizeRequired(airControlAreaId, "airControlAreaId");
        final String normalizedCountryId = normalizeRequired(countryId, "countryId");

        if (airportRepository.existsByIataCode(normalizedIata)) {
            throw new IllegalArgumentException("IATA code already exists");
        }

        if (airportRepository.existsByIcaoCode(normalizedIcao)) {
            throw new IllegalArgumentException("ICAO code already exists");
        }

        final AirControlArea area = airControlAreaRepository
                .findByAreaCode(normalizedAreaCode)
                .orElseThrow(() ->
                        new IllegalArgumentException("Air control area does not exist"));

        if (!area.containsStrictly(coordinates)) {
            throw new IllegalArgumentException(
                    "Airport coordinates are outside the air control area");
        }

        final Airport airport = new Airport(
                name,
                town,
                normalizedIata,
                normalizedIcao,
                coordinates,
                altitude,
                normalizedAreaCode,
                normalizedCountryId
        );

        return airportRepository.save(airport);
    }

    public Airport registerAirport(
            final String name,
            final String town,
            final String iataCode,
            final String icaoCode,
            final AirportCoordinates coordinates,
            final double altitude,
            final String airControlAreaId) {

        return registerAirport(
                name,
                town,
                iataCode,
                icaoCode,
                coordinates,
                altitude,
                airControlAreaId,
                "N/A"
        );
    }

    private static String normalizeRequired(final String value, final String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}