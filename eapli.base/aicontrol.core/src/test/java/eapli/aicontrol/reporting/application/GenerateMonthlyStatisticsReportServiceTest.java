package eapli.aicontrol.reporting.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.reporting.domain.AreaCode;
import eapli.aicontrol.reporting.domain.MonthlyStatisticsReportGenerator;
import eapli.aicontrol.reporting.domain.Report;
import eapli.aicontrol.reporting.domain.ReportPeriod;
import eapli.aicontrol.reporting.domain.ReportRenderer;
import eapli.aicontrol.reporting.domain.ReportType;
import eapli.aicontrol.reporting.domain.SimulationViolationSummary;
import eapli.aicontrol.reporting.domain.UserEmail;
import eapli.aicontrol.reporting.repositories.MonthlyStatisticsRepository;
import eapli.aicontrol.reporting.repositories.SimulationReportReader;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GenerateMonthlyStatisticsReportServiceTest {

    @Test
    void generateCollectsReportAndRendersOutput() {
        final MonthlyStatisticsReportGenerator generator = mock(MonthlyStatisticsReportGenerator.class);
        final ReportRenderer renderer = mock(ReportRenderer.class);
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);
        when(areas.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(sampleArea()));

        final Report draft = new Report(
                ReportType.MONTHLY_STATISTICS,
                new ReportPeriod(2026, 6),
                Instant.now(),
                new AreaCode("PT_NORTH"),
                new UserEmail("fco@aicontrol.local"),
                null,
                Map.of(),
                0,
                Map.of(),
                0,
                SimulationViolationSummary.empty());
        when(generator.collect(any(AreaCode.class), any(ReportPeriod.class), any(UserEmail.class))).thenReturn(draft);
        when(renderer.render(any(Report.class))).thenReturn("rendered-report");

        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(generator, renderer, areas);

        final String output = service.generate("PT_NORTH", 2026, 6, "fco@aicontrol.local");

        assertTrue(output.contains("rendered-report"));
        final ArgumentCaptor<UserEmail> emailCaptor = ArgumentCaptor.forClass(UserEmail.class);
        verify(generator).collect(any(AreaCode.class), any(ReportPeriod.class), emailCaptor.capture());
        assertEquals("fco@aicontrol.local", emailCaptor.getValue().address());
    }

    @Test
    void generateRejectsUnknownAreaCode() {
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);
        when(areas.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());
        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(
                        mock(MonthlyStatisticsReportGenerator.class),
                        mock(ReportRenderer.class),
                        areas);

        assertThrows(IllegalArgumentException.class,
                () -> service.generate("UNKNOWN", 2026, 6, "fco@aicontrol.local"));
    }

    @Test
    void generateRejectsInvalidPeriod() {
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);
        when(areas.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(sampleArea()));
        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(
                        mock(MonthlyStatisticsRepository.class),
                        mock(SimulationReportReader.class),
                        areas);

        assertThrows(IllegalArgumentException.class,
                () -> service.generate("PT_NORTH", 2026, 13, "fco@aicontrol.local"));
    }

    @Test
    void generateRejectsMissingInputs() {
        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(
                        mock(MonthlyStatisticsRepository.class),
                        mock(SimulationReportReader.class),
                        mock(AirControlAreaRepository.class));

        assertThrows(IllegalArgumentException.class, () -> service.generate(" ", 2026, 6, "fco@x.com"));
        assertThrows(IllegalArgumentException.class, () -> service.generate("PT_NORTH", 2026, 6, " "));
    }

    @Test
    void constructorRejectsNullDependencies() {
        final MonthlyStatisticsReportGenerator generator = mock(MonthlyStatisticsReportGenerator.class);
        final ReportRenderer renderer = mock(ReportRenderer.class);
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);

        assertThrows(NullPointerException.class,
                () -> new GenerateMonthlyStatisticsReportService(null, renderer, areas));
        assertThrows(NullPointerException.class,
                () -> new GenerateMonthlyStatisticsReportService(generator, null, areas));
        assertThrows(NullPointerException.class,
                () -> new GenerateMonthlyStatisticsReportService(generator, renderer, null));
    }

    @Test
    void repositoryOnlyConvenienceConstructorUsesDefaultSimulationReader() {
        final MonthlyStatisticsRepository repository = mock(MonthlyStatisticsRepository.class);
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);
        when(areas.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(sampleArea()));
        stubEmptyStatistics(repository);

        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(repository, areas);

        final String output = service.generate("PT_NORTH", 2026, 6, "fco@aicontrol.local");
        assertTrue(output.contains("Simulation violations"));
    }

    @Test
    void convenienceConstructorBuildsEndToEndReport() {
        final MonthlyStatisticsRepository repository = mock(MonthlyStatisticsRepository.class);
        final SimulationReportReader simulationReportReader = mock(SimulationReportReader.class);
        final AirControlAreaRepository areas = mock(AirControlAreaRepository.class);
        when(areas.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(sampleArea()));
        stubEmptyStatistics(repository);
        when(simulationReportReader.aggregateViolationsInPeriod("PT_NORTH", 2026, 6))
                .thenReturn(SimulationViolationSummary.empty());

        final GenerateMonthlyStatisticsReportService service =
                new GenerateMonthlyStatisticsReportService(repository, simulationReportReader, areas);

        final String output = service.generate("PT_NORTH", 2026, 6, "fco@aicontrol.local");
        assertTrue(output.contains("MONTHLY_STATISTICS"));
        assertTrue(output.contains("PT_NORTH"));
    }

    private static void stubEmptyStatistics(final MonthlyStatisticsRepository repository) {
        final java.util.Map<eapli.aicontrol.flightplanmanagement.domain.PlanStatus, Long> plans =
                new java.util.EnumMap<>(eapli.aicontrol.flightplanmanagement.domain.PlanStatus.class);
        for (final var status : eapli.aicontrol.flightplanmanagement.domain.PlanStatus.values()) {
            plans.put(status, 0L);
        }
        final java.util.Map<eapli.aicontrol.pilotmanagement.domain.PilotStatus, Long> pilots =
                new java.util.EnumMap<>(eapli.aicontrol.pilotmanagement.domain.PilotStatus.class);
        for (final var status : eapli.aicontrol.pilotmanagement.domain.PilotStatus.values()) {
            pilots.put(status, 0L);
        }
        when(repository.countRegisteredPlansByStatusInPeriod("PT_NORTH", 2026, 6)).thenReturn(plans);
        when(repository.countDeparturesInPeriod("PT_NORTH", 2026, 6)).thenReturn(0L);
        when(repository.countPilotsByRosterStatus("PT_NORTH")).thenReturn(pilots);
        when(repository.countActiveRoutes("PT_NORTH")).thenReturn(0L);
    }

    private static AirControlArea sampleArea() {
        return new AirControlArea("PT_NORTH", 40.0, -10.0, 42.0, -8.0);
    }
}
