package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.imports.CsvWeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.imports.WeatherImportParser;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.nio.file.Path;
import java.util.Objects;

@UseCaseController
public class BulkImportWeatherDataController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final BulkImportWeatherDataService service;

    public BulkImportWeatherDataController() {
        this(WeatherDataRepositoryProvider.get(), AirControlAreaRepositoryProvider.get(), new CsvWeatherImportParser());
    }

    BulkImportWeatherDataController(final WeatherDataRepository weatherRepository,
                                    final AirControlAreaRepository areaRepository,
                                    final WeatherImportParser parser) {
        this(AuthzRegistry.authorizationService(), weatherRepository, areaRepository, parser);
    }

    BulkImportWeatherDataController(final AuthorizationService authz,
                                    final WeatherDataRepository weatherRepository,
                                    final AirControlAreaRepository areaRepository,
                                    final WeatherImportParser parser) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = new BulkImportWeatherDataService(weatherRepository, areaRepository, parser);
    }

    public BulkWeatherImportResult importBulkWeatherData(final String dataSourceId, final Path filePath) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        return service.importBulk(dataSourceId, filePath, currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
