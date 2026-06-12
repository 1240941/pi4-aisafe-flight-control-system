package eapli.aicontrol.app.backoffice.console.presentation.reporting;

import eapli.aicontrol.reporting.application.GenerateSimulationReportController;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.nio.file.Path;

public class GenerateSimulationReportUI extends AbstractUI {

    private final GenerateSimulationReportController controller =
            new GenerateSimulationReportController();

    @Override
    protected boolean doShow() {

        System.out.println("=== Generate Simulation Report (US111) ===");

        try {
            final String inputPathStr = Console.readNonEmptyLine(
                    "Path to simulation_report.txt:",
                    "Input path is required");

            final String outputPathStr = Console.readLine(
                    "Output report file path (default: simulation_summary_report.txt):");

            final Path inputPath = Path.of(inputPathStr.trim());

            final Path outputPath = (outputPathStr == null || outputPathStr.isBlank())
                    ? Path.of("simulation_summary_report.txt")
                    : Path.of(outputPathStr.trim());

            final Path result = controller.generateReport(inputPath, outputPath);

            System.out.println("\nReport generated successfully!");
            System.out.println("Saved at: " + result.toAbsolutePath());

        } catch (final Exception ex) {
            System.out.println("Error generating simulation report: " + ex.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Generate Simulation Report";
    }
}