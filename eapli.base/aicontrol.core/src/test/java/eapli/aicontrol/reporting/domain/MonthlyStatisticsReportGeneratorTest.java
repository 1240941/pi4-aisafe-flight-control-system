package eapli.aicontrol.reporting.domain;

import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.pilotmanagement.domain.PilotStatus;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
import eapli.aicontrol.reporting.repositories.SimulationReportReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MonthlyStatisticsReportGeneratorTest {

    private MonthlyStatisticsRepository repository;
    private SimulationReportReader simulationReportReader;
    private MonthlyStatisticsReportGenerator generator;

    @BeforeEach
    void setUp() {
        repository = mock(MonthlyStatisticsRepository.class);
        simulationReportReader = mock(SimulationReportReader.class);
        generator = new MonthlyStatisticsReportGenerator(repository, simulationReportReader);
    }

    @Test
    void collectBuildsFlatReportFromStatisticsAndViolations() {
        final Map<PlanStatus, Long> plans = new EnumMap<>(PlanStatus.class);
        plans.put(PlanStatus.DRAFT, 2L);
        plans.put(PlanStatus.VALIDATED, 1L);
        final Map<PilotStatus, Long> pilots = new EnumMap<>(PilotStatus.class);
        pilots.put(PilotStatus.ACTIVE, 5L);
        pilots.put(PilotStatus.INACTIVE, 1L);
        final SimulationViolationSummary violations = new SimulationViolationSummary(4, 1, 1, 0);

        when(repository.countRegisteredPlansByStatusInPeriod("PT_NORTH", 2026, 6)).thenReturn(plans);
        when(repository.countDeparturesInPeriod("PT_NORTH", 2026, 6)).thenReturn(3L);
        when(repository.countPilotsByRosterStatus("PT_NORTH")).thenReturn(pilots);
        when(repository.countActiveRoutes("PT_NORTH")).thenReturn(4L);
        when(simulationReportReader.aggregateViolationsInPeriod("PT_NORTH", 2026, 6)).thenReturn(violations);

        final Report report = generator.collect(
                new AreaCode("PT_NORTH"),
                new ReportPeriod(2026, 6),
                new UserEmail("fco@aicontrol.local"));

        assertEquals(ReportType.MONTHLY_STATISTICS, report.type());
        assertEquals(2, report.registeredPlansByStatus().get(PlanStatus.DRAFT));
        assertEquals(1, report.registeredPlansByStatus().get(PlanStatus.VALIDATED));
        assertEquals(3, report.departuresInPeriod());
        assertEquals(5, report.pilotsByRosterStatus().get(PilotStatus.ACTIVE));
        assertEquals(4, report.activeRoutes());
        assertEquals(4, report.violationSummary().simulationsInPeriod());
        assertEquals(1, report.violationSummary().simulationsFailed());
    }

    @Test
    void collectRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> generator.collect(null, new ReportPeriod(2026, 6), new UserEmail("a@b.com")));
        assertThrows(NullPointerException.class,
                () -> generator.collect(new AreaCode("PT_NORTH"), null, new UserEmail("a@b.com")));
        assertThrows(NullPointerException.class,
                () -> generator.collect(new AreaCode("PT_NORTH"), new ReportPeriod(2026, 6), null));
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new MonthlyStatisticsReportGenerator(null, simulationReportReader));
        assertThrows(NullPointerException.class,
                () -> new MonthlyStatisticsReportGenerator(repository, null));
    }
}
