package eapli.aicontrol.reporting.application;

import eapli.aicontrol.reporting.domain.SimulationReport;
import eapli.aicontrol.reporting.infrastructure.SimulationSummaryParser;
import eapli.aicontrol.reporting.infrastructure.SimulationSummaryReportWriter;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class GenerateSimulationReportServiceTest {

    @Test
    void generateParsesAndWritesReportSuccessfully() throws Exception {
        final Path input = Path.of("input.xml");
        final Path output = Path.of("output.xml");
        final SimulationReport report = mock(SimulationReport.class);

        try (MockedStatic<SimulationSummaryParser> parserMock =
                     mockStatic(SimulationSummaryParser.class);
             MockedStatic<SimulationSummaryReportWriter> writerMock =
                     mockStatic(SimulationSummaryReportWriter.class)) {

            parserMock
                    .when(() -> SimulationSummaryParser.parse(input))
                    .thenReturn(report);

            writerMock
                    .when(() -> SimulationSummaryReportWriter.write(report, output))
                    .thenAnswer(inv -> null);

            final GenerateSimulationReportService service =
                    new GenerateSimulationReportService();

            final Path result = service.generateReport(input, output);

            assertEquals(output, result);

            parserMock.verify(() -> SimulationSummaryParser.parse(input));
            writerMock.verify(() -> SimulationSummaryReportWriter.write(report, output));
        }
    }

    @Test
    void generatePropagatesIOExceptionFromParser() {
        final Path input = Path.of("input.xml");
        final Path output = Path.of("output.xml");

        try (MockedStatic<SimulationSummaryParser> parserMock =
                     mockStatic(SimulationSummaryParser.class);
             MockedStatic<SimulationSummaryReportWriter> writerMock =
                     mockStatic(SimulationSummaryReportWriter.class)) {

            parserMock
                    .when(() -> SimulationSummaryParser.parse(input))
                    .thenThrow(new IOException("parse error"));

            final GenerateSimulationReportService service =
                    new GenerateSimulationReportService();

            assertThrows(IOException.class,
                    () -> service.generateReport(input, output));

            writerMock.verifyNoInteractions();
        }
    }

    @Test
    void generatePropagatesIOExceptionFromWriter() throws Exception {
        final Path input = Path.of("input.xml");
        final Path output = Path.of("output.xml");
        final SimulationReport report = mock(SimulationReport.class);

        try (MockedStatic<SimulationSummaryParser> parserMock =
                     mockStatic(SimulationSummaryParser.class);
             MockedStatic<SimulationSummaryReportWriter> writerMock =
                     mockStatic(SimulationSummaryReportWriter.class)) {

            parserMock
                    .when(() -> SimulationSummaryParser.parse(input))
                    .thenReturn(report);

            writerMock
                    .when(() -> SimulationSummaryReportWriter.write(report, output))
                    .thenThrow(new IOException("write error"));

            final GenerateSimulationReportService service =
                    new GenerateSimulationReportService();

            assertThrows(IOException.class,
                    () -> service.generateReport(input, output));
        }
    }
}