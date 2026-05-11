package eapli.aicontrol.fleetmanagement.repositories;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;

import java.util.List;
import java.util.Optional;

public interface FleetAircraftRepository {

    FleetAircraft save(FleetAircraft aircraft);

    List<FleetAircraft> listByCompany(String companyName);

    List<FleetAircraft> listByCompanyAndModel(String companyName, String modelName);

    List<FleetAircraft> listByCompanyAndMaker(String companyName, String manufacturerName);

    List<FleetAircraft> listByCompanyAndCapacity(String companyName, int maxPassengerSeats);

    List<FleetAircraft> listByCompanyAndAgeYears(String companyName, int ageYears);

    Optional<FleetAircraft> findByRegistrationAndCompany(String registration, String companyName);

    boolean hasPendingFlightsFor(String registration, String companyName);
}
