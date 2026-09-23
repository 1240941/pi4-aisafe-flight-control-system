package eapli.aicontrol.reporting.domain;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class Report {

    private final ReportType type;
    private final ReportPeriod period;
    private final Instant generatedAt;
    private final AreaCode areaCode;
    private final UserEmail generatedBy;
    private final FlightDesignator analyzes;
    private final Map<PlanStatus, Integer> registeredPlansByStatus;
    private final int departuresInPeriod;
    private final Map<PilotStatus, Integer> pilotsByRosterStatus;
    private final int activeRoutes;
    private final SimulationViolationSummary violationSummary;

    public Report(final ReportType type,
                  final ReportPeriod period,
                  final Instant generatedAt,
                  final AreaCode areaCode,
                  final UserEmail generatedBy,
                  final FlightDesignator analyzes,
                  final Map<PlanStatus, Integer> registeredPlansByStatus,
                  final int departuresInPeriod,
                  final Map<PilotStatus, Integer> pilotsByRosterStatus,
                  final int activeRoutes,
                  final SimulationViolationSummary violationSummary) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.period = Objects.requireNonNull(period, "period must not be null");
        this.generatedAt = Objects.requireNonNull(generatedAt, "generatedAt must not be null");
        this.areaCode = Objects.requireNonNull(areaCode, "areaCode must not be null");
        this.generatedBy = Objects.requireNonNull(generatedBy, "generatedBy must not be null");
        this.analyzes = analyzes;
        this.registeredPlansByStatus = copyPlanStatusMap(registeredPlansByStatus);
        this.departuresInPeriod = departuresInPeriod;
        this.pilotsByRosterStatus = copyPilotStatusMap(pilotsByRosterStatus);
        this.activeRoutes = activeRoutes;
        this.violationSummary = Objects.requireNonNull(violationSummary, "violationSummary must not be null");
    }

    public ReportType type() {
        return type;
    }

    public ReportPeriod period() {
        return period;
    }

    public Instant generatedAt() {
        return generatedAt;
    }

    public AreaCode areaCode() {
        return areaCode;
    }

    public UserEmail generatedBy() {
        return generatedBy;
    }

    public FlightDesignator analyzes() {
        return analyzes;
    }

    public Map<PlanStatus, Integer> registeredPlansByStatus() {
        return registeredPlansByStatus;
    }

    public int departuresInPeriod() {
        return departuresInPeriod;
    }

    public Map<PilotStatus, Integer> pilotsByRosterStatus() {
        return pilotsByRosterStatus;
    }

    public int activeRoutes() {
        return activeRoutes;
    }

    public SimulationViolationSummary violationSummary() {
        return violationSummary;
    }

    private static Map<PlanStatus, Integer> copyPlanStatusMap(final Map<PlanStatus, Integer> source) {
        final Map<PlanStatus, Integer> copy = new EnumMap<>(PlanStatus.class);
        if (source != null) {
            copy.putAll(source);
        }
        for (final PlanStatus status : PlanStatus.values()) {
            copy.putIfAbsent(status, 0);
        }
        return Map.copyOf(copy);
    }

    private static Map<PilotStatus, Integer> copyPilotStatusMap(final Map<PilotStatus, Integer> source) {
        final Map<PilotStatus, Integer> copy = new EnumMap<>(PilotStatus.class);
        if (source != null) {
            copy.putAll(source);
        }
        for (final PilotStatus status : PilotStatus.values()) {
            copy.putIfAbsent(status, 0);
        }
        return Map.copyOf(copy);
    }
}
