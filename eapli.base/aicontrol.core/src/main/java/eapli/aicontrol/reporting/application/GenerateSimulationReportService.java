package eapli.aicontrol.reporting.application;

import eapli.aicontrol.reporting.domain.SimulationReport;
import eapli.aicontrol.reporting.infrastructure.SimulationSummaryParser;
import eapli.aicontrol.reporting.infrastructure.SimulationSummaryReportWriter;

import java.io.IOException;
import java.nio.file.Path;

public class GenerateSimulationReportService {

    public Path generateReport(
            final Path simulatorReport,
            final Path outputReport) throws IOException {

        final SimulationReport report =
                SimulationSummaryParser.parse(simulatorReport);

        SimulationSummaryReportWriter.write(
                report,
                outputReport);

        return outputReport;
    }
}