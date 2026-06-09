package eapli.aicontrol.reporting.domain;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
import eapli.aicontrol.reporting.repositories.SimulationReportReader;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * US112 — collects monthly statistics from operational aggregates.
 */
public class MonthlyStatisticsReportGenerator {

    private final MonthlyStatisticsRepository statisticsRepository;
    private final SimulationReportReader simulationReportReader;

    public MonthlyStatisticsReportGenerator(final MonthlyStatisticsRepository statisticsRepository,
                                            final SimulationReportReader simulationReportReader) {
        this.statisticsRepository = Objects.requireNonNull(statisticsRepository);
        this.simulationReportReader = Objects.requireNonNull(simulationReportReader);
    }

    public Report collect(final AreaCode areaCode, final ReportPeriod period, final UserEmail generatedBy) {
        Objects.requireNonNull(areaCode, "areaCode must not be null");
        Objects.requireNonNull(period, "period must not be null");
        Objects.requireNonNull(generatedBy, "generatedBy must not be null");

        final String code = areaCode.code();
        final Map<PlanStatus, Integer> plansByStatus = toIntPlanMap(
                statisticsRepository.countRegisteredPlansByStatusInPeriod(code, period.year(), period.month()));
        final int departures = Math.toIntExact(
                statisticsRepository.countDeparturesInPeriod(code, period.year(), period.month()));
        final Map<PilotStatus, Integer> pilotsByStatus = toIntPilotMap(
                statisticsRepository.countPilotsByRosterStatus(code));
        final int activeRoutes = Math.toIntExact(statisticsRepository.countActiveRoutes(code));
        final SimulationViolationSummary violationSummary =
                simulationReportReader.aggregateViolationsInPeriod(code, period.year(), period.month());

        return new Report(
                ReportType.MONTHLY_STATISTICS,
                period,
                Instant.now(),
                areaCode,
                generatedBy,
                null,
                plansByStatus,
                departures,
                pilotsByStatus,
                activeRoutes,
                violationSummary);
    }

    private static Map<PlanStatus, Integer> toIntPlanMap(final Map<PlanStatus, Long> source) {
        final Map<PlanStatus, Integer> map = new EnumMap<>(PlanStatus.class);
        for (final PlanStatus status : PlanStatus.values()) {
            map.put(status, source.getOrDefault(status, 0L).intValue());
        }
        return map;
    }

    private static Map<PilotStatus, Integer> toIntPilotMap(final Map<PilotStatus, Long> source) {
        final Map<PilotStatus, Integer> map = new EnumMap<>(PilotStatus.class);
        for (final PilotStatus status : PilotStatus.values()) {
            map.put(status, source.getOrDefault(status, 0L).intValue());
        }
        return map;
    }
}
