package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.persistence.impl.jpa.dto.FleetAircraftDTO;

public final class FleetAircraftMapper {

    private FleetAircraftMapper() {
    }

    public static FleetAircraft toDomain(final FleetAircraftDTO dto, final int maxPassengerSeats) {
        if (dto == null) {
            return null;
        }
        return new FleetAircraft(
                dto.registration(),
                dto.companyName(),
                dto.modelName(),
                dto.manufacturerName(),
                maxPassengerSeats,
                dto.manufactureDate(),
                dto.operationalStatus(),
                dto.countryIsoCode(),
                dto.engineModelName(),
                dto.engineManufacturerName(),
                dto.economySeats(),
                dto.businessSeats(),
                dto.firstSeats());
    }

    public static FleetAircraftDTO toDto(final FleetAircraft aircraft) {
        if (aircraft == null) {
            return null;
        }
        return new FleetAircraftDTO(
                aircraft.registration(),
                aircraft.companyName(),
                aircraft.modelName(),
                aircraft.manufacturerName(),
                aircraft.manufactureDate(),
                aircraft.operationalStatus(),
                aircraft.countryIsoCode(),
                aircraft.engineModelName(),
                aircraft.engineManufacturerName(),
                aircraft.economySeats(),
                aircraft.businessSeats(),
                aircraft.firstSeats());
    }
}
