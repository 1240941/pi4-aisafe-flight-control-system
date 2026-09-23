package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.persistence.impl.jpa.dto.AirportCoordinatesDTO;
import eapli.aicontrol.persistence.impl.jpa.dto.AirportDTO;

public final class AirportMapper {

    private AirportMapper() {
    }

    public static Airport toDomain(final AirportDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Airport(
                dto.name(),
                dto.town(),
                dto.iataCode(),
                dto.icaoCode(),
                toDomainCoordinates(dto.coordinates()),
                dto.altitude(),
                dto.airControlAreaId(),
                dto.countryId());
    }

    public static AirportDTO toDto(final Airport airport) {
        if (airport == null) {
            return null;
        }
        return new AirportDTO(
                airport.name(),
                airport.town(),
                airport.iataCode(),
                airport.icaoCode(),
                toDtoCoordinates(airport.coordinates()),
                airport.altitude(),
                airport.airControlAreaId(),
                airport.countryId());
    }

    private static AirportCoordinates toDomainCoordinates(final AirportCoordinatesDTO dto) {
        if (dto == null) {
            return null;
        }
        return new AirportCoordinates(dto.latitude(), dto.longitude());
    }

    private static AirportCoordinatesDTO toDtoCoordinates(final AirportCoordinates coordinates) {
        if (coordinates == null) {
            return null;
        }
        return new AirportCoordinatesDTO(coordinates.latitude(), coordinates.longitude());
    }
}
