package eapli.aicontrol.fleetmanagement.application;

import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.CertifiedEngineReference;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.time.LocalDate;
import java.util.Objects;

/**
 * US070 — add an aircraft instance to the collaborator's company fleet.
 */
public class AddAircraftToFleetService {

    private final FleetAircraftRepository fleetRepository;
    private final AircraftModelRepository aircraftModelRepository;
    private final DomainUserRepository domainUsers;

    public AddAircraftToFleetService(final FleetAircraftRepository fleetRepository,
                                     final AircraftModelRepository aircraftModelRepository,
                                     final DomainUserRepository domainUsers) {
        this.fleetRepository = Objects.requireNonNull(fleetRepository);
        this.aircraftModelRepository = Objects.requireNonNull(aircraftModelRepository);
        this.domainUsers = Objects.requireNonNull(domainUsers);
    }

    public FleetAircraft addAircraftToMyCompanyFleet(final String collaboratorEmail,
                                                       final String registration,
                                                       final String modelName,
                                                       final String manufacturerName,
                                                       final LocalDate manufactureDate,
                                                       final OperationalStatus operationalStatus,
                                                       final String countryIsoCode,
                                                       final String engineModelName,
                                                       final String engineManufacturerName,
                                                       final int economySeats,
                                                       final int businessSeats,
                                                       final int firstSeats) {
        if (collaboratorEmail == null || collaboratorEmail.isBlank()) {
            throw new IllegalArgumentException("collaborator email is required");
        }
        if (registration == null || registration.isBlank()) {
            throw new IllegalArgumentException("aircraft registration is required");
        }
        if (modelName == null || modelName.isBlank()) {
            throw new IllegalArgumentException("aircraft model name is required");
        }
        if (manufacturerName == null || manufacturerName.isBlank()) {
            throw new IllegalArgumentException("manufacturer name is required");
        }
        Objects.requireNonNull(manufactureDate, "manufactureDate");
        Objects.requireNonNull(operationalStatus, "operationalStatus");

        final String company = requireCompanyScope(collaboratorEmail);
        final String normalizedRegistration = registration.trim();

        if (fleetRepository.existsByRegistration(normalizedRegistration)) {
            throw new IllegalArgumentException("Aircraft registration is already in use");
        }

        final AircraftModel model = aircraftModelRepository
                .findByNameAndManufacturer(modelName.trim(), manufacturerName.trim())
                .orElseThrow(() -> new IllegalArgumentException("Aircraft model not found"));

        final CertifiedEngineReference chosenEngine = new CertifiedEngineReference(engineModelName, engineManufacturerName);
        if (!model.certifiedEngines().contains(chosenEngine)) {
            throw new IllegalArgumentException("Engine is not certified for this aircraft model");
        }

        final FleetAircraft aircraft = new FleetAircraft(
                normalizedRegistration,
                company,
                model.modelName(),
                model.manufacturerName(),
                model.maxPassengerSeats(),
                manufactureDate,
                operationalStatus,
                countryIsoCode,
                chosenEngine.engineModelName(),
                chosenEngine.engineManufacturerName(),
                economySeats,
                businessSeats,
                firstSeats);

        return fleetRepository.save(aircraft);
    }

    private String requireCompanyScope(final String collaboratorEmail) {
        return domainUsers.airTransportCompanyNameForUserEmail(collaboratorEmail.trim())
                .orElseThrow(() -> new IllegalStateException("No air transport company scope for user"));
    }
}
