package eapli.aicontrol.app.backoffice.console.presentation.weatherdata;

import eapli.aicontrol.weatherdatamanagement.application.BulkImportWeatherDataController;
import eapli.aicontrol.weatherdatamanagement.application.BulkWeatherImportResult;
import eapli.framework.infrastructure.authz.application.exceptions.UnauthorizedException;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.nio.file.Path;

public class BulkImportWeatherDataUI extends AbstractUI {
    private final BulkImportWeatherDataController controller = new BulkImportWeatherDataController();

    @Override
    protected boolean doShow() {
        final String dataSourceId = Console.readNonEmptyLine("Data source id:", "Data source id is mandatory");
        final String rawPath = Console.readNonEmptyLine("Path to CSV file:", "File path is mandatory").replace("\"", "");

        try {
            final BulkWeatherImportResult result = controller.importBulkWeatherData(dataSourceId, Path.of(rawPath));
            if (result.ok()) {
                System.out.printf("Bulk weather import succeeded: %d record(s) imported.%n", result.importedCount());
            } else {
                System.out.println("Bulk weather import failed:");
                result.issues().forEach(i ->
                        System.out.printf("  row=%d col=%d :: %s%n", i.row(), i.column(), i.message()));
            }
        } catch (final UnauthorizedException ex) {
            System.out.println("Not authorized (WEATHER_PERSON role required).");
        } catch (final IllegalArgumentException | IllegalStateException ex) {
            System.out.println("Unable to import weather data: " + ex.getMessage());
        }
        return false;
    }

    @Override
    public String headline() {
        return "Import Bulk Weather Data";
    }
}
