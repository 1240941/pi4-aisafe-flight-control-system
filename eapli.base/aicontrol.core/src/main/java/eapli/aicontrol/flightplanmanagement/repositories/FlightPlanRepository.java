package eapli.aicontrol.flightplanmanagement.repositories;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface FlightPlanRepository {

    boolean existsByFlightId(String flightId);

    ImportedFlightPlan save(ImportedFlightPlan plan);

    Optional<ImportedFlightPlan> findByFlightId(String flightId);

    Set<String> knownFlightIds();

    boolean existsByFlightDesignator(String flightDesignator);

    FlightPlan saveRegistered(FlightPlan plan);

    boolean existsRegisteredDepartureStrictlyAfter(String routeName, LocalDate afterDate);

    boolean existsAssignedToPilotEmail(String pilotEmail);

    Optional<FlightPlan> findRegisteredByFlightDesignator(String flightDesignator);

    List<FlightPlan> findAllRegistered();

    List<ImportedFlightPlan> findAllImported();
}
