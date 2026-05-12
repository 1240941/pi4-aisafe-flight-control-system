package eapli.aicontrol.fleetmanagement.repositories;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;

import java.util.List;
import java.util.Optional;

public interface FleetAircraftRepository {

    /**
     * Global uniqueness of aircraft registration (US070).
     */
    boolean existsByRegistration(String registration);

    FleetAircraft save(FleetAircraft aircraft);

    List<FleetAircraft> listByCompany(String companyName);

    List<FleetAircraft> listByCompanyAndModel(String companyName, String modelName);

    List<FleetAircraft> listByCompanyAndMaker(String companyName, String manufacturerName);

    List<FleetAircraft> listByCompanyAndCapacity(String companyName, int maxPassengerSeats);

    List<FleetAircraft> listByCompanyAndAgeYears(String companyName, int ageYears);

    Optional<FleetAircraft> findByRegistrationAndCompany(String registration, String companyName);

    boolean hasPendingFlightsFor(String registration, String companyName);

    /**
     * True when the aircraft exists in the company fleet and is {@link OperationalStatus#RETIRED}.
     * Intended for flight-registration use cases (US071.2) once implemented.
     */
    default boolean isRetiredInCompanyFleet(final String registration, final String companyName) {
        return findByRegistrationAndCompany(registration, companyName)
                .map(a -> a.operationalStatus() == OperationalStatus.RETIRED)
                .orElse(false);
    }
}
