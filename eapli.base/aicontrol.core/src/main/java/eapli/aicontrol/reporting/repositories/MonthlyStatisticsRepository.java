package eapli.aicontrol.reporting.repositories;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;

import java.util.Map;

/**
 * Read-only statistics aggregates for US112 monthly reports.
 */
public interface MonthlyStatisticsRepository {

    Map<PlanStatus, Long> countRegisteredPlansByStatusInPeriod(String areaCode, int year, int month);

    long countDeparturesInPeriod(String areaCode, int year, int month);

    Map<PilotStatus, Long> countPilotsByRosterStatus(String areaCode);

    long countActiveRoutes(String areaCode);
}
