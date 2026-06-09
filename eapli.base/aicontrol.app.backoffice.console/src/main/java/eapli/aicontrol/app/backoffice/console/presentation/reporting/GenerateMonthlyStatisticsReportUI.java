package eapli.aicontrol.app.backoffice.console.presentation.reporting;

import eapli.aicontrol.reporting.application.GenerateMonthlyStatisticsReportController;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

public class GenerateMonthlyStatisticsReportUI extends AbstractUI {

    private final GenerateMonthlyStatisticsReportController controller =
            new GenerateMonthlyStatisticsReportController();

    @Override
    protected boolean doShow() {
        System.out.println("Generate monthly statistics report for an air control area.");

        final String areaCode = Console.readNonEmptyLine("Air control area code:", "Area code is mandatory");
        final int year = readYear();
        final int month = readMonth();

        try {
            final String report = controller.generate(areaCode, year, month);
            System.out.println();
            System.out.println(report);
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (FLIGHT_CONTROL_OPERATOR role required).");
        } catch (final IllegalArgumentException ex) {
            System.out.println("Unable to generate report: " + ex.getMessage());
        }
        return false;
    }

    private static int readYear() {
        while (true) {
            final String raw = Console.readNonEmptyLine("Report year (e.g. 2026):", "Year is mandatory");
            try {
                return Integer.parseInt(raw.trim());
            } catch (final NumberFormatException ex) {
                System.out.println("Invalid year.");
            }
        }
    }

    private static int readMonth() {
        while (true) {
            final String raw = Console.readNonEmptyLine("Report month (1-12):", "Month is mandatory");
            try {
                return Integer.parseInt(raw.trim());
            } catch (final NumberFormatException ex) {
                System.out.println("Invalid month.");
            }
        }
    }

    @Override
    public String headline() {
        return "Monthly statistics report";
    }
}
