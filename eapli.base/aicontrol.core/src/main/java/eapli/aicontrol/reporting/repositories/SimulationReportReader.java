package eapli.aicontrol.reporting.repositories;

import eapli.aicontrol.reporting.domain.SimulationViolationSummary;

public interface SimulationReportReader {

    SimulationViolationSummary aggregateViolationsInPeriod(String areaCode, int year, int month);
}
