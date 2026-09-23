package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;

import java.util.List;
import java.util.Objects;

public class ListRegisteredFlightPlansService {

    private final FlightPlanRepository flightPlanRepository;

    public ListRegisteredFlightPlansService(final FlightPlanRepository flightPlanRepository) {
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
    }

    public List<FlightPlan> listRegistered() {
        return flightPlanRepository.findAllRegistered();
    }

    public List<ImportedFlightPlan> listImported() {
        return flightPlanRepository.findAllImported();
    }
}
