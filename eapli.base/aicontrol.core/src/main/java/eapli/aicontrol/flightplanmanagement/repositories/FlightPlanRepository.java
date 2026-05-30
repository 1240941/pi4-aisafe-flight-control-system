package eapli.aicontrol.flightplanmanagement.repositories;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;

import java.util.Optional;
import java.util.Set;

public interface FlightPlanRepository {

    boolean existsByFlightId(String flightId);

    ImportedFlightPlan save(ImportedFlightPlan plan);

    Optional<ImportedFlightPlan> findByFlightId(String flightId);

    Set<String> knownFlightIds();

    boolean existsByFlightDesignator(String flightDesignator);

    FlightPlan saveRegistered(FlightPlan plan);
}
