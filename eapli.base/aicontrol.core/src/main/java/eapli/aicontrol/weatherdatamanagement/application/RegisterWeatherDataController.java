package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDateTime;
import java.util.Objects;

@UseCaseController
public class RegisterWeatherDataController {
    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final RegisterWeatherDataService service;

    public RegisterWeatherDataController() {
        this(WeatherDataRepositoryProvider.get(), AirControlAreaRepositoryProvider.get());
    }

    RegisterWeatherDataController(final WeatherDataRepository weatherRepository,
                                  final AirControlAreaRepository areaRepository) {
        this(AuthzRegistry.authorizationService(), weatherRepository, areaRepository);
    }

    RegisterWeatherDataController(final AuthorizationService authz,
                                  final WeatherDataRepository weatherRepository,
                                  final AirControlAreaRepository areaRepository) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = new RegisterWeatherDataService(weatherRepository, areaRepository);
    }

    public WeatherData registerWeatherData(final String areaCode, final LocalDateTime date, final double windDirection,
                                           final double windSpeed) {
        authz.ensureAuthenticatedUserHasAnyOf(AiControlRoles.WEATHER_PERSON);
        return service.registerWeatherData(areaCode, date, windDirection, windSpeed, currentUserEmail());
    }

    private String currentUserEmail() {
        return authz.session()
                .orElseThrow(() -> new IllegalStateException("No active session"))
                .authenticatedUser()
                .email()
                .toString();
    }
}
