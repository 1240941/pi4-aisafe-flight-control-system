package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.usermanagement.domain.AiControlRoles;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.framework.application.UseCaseController;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;

import java.time.LocalDate;
import java.util.Objects;

@UseCaseController
public class ConsultWeatherDataController {

    private AuthorizationService authz = AuthzRegistry.authorizationService();
    private final ConsultWeatherDataService service;

    public ConsultWeatherDataController() {
        this(WeatherDataRepositoryProvider.get(), AirControlAreaRepositoryProvider.get());
    }

    ConsultWeatherDataController(final WeatherDataRepository weatherRepository,
                                 final AirControlAreaRepository areaRepository) {
        this(AuthzRegistry.authorizationService(), weatherRepository, areaRepository);
    }

    ConsultWeatherDataController(final AuthorizationService authz,
                                 final WeatherDataRepository weatherRepository,
                                 final AirControlAreaRepository areaRepository) {
        this.authz = Objects.requireNonNull(authz, "authz must not be null");
        this.service = new ConsultWeatherDataService(weatherRepository, areaRepository);
    }

    public Iterable<WeatherData> consultWeatherData(final String areaCode, final LocalDate day) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.WEATHER_PERSON,
                AiControlRoles.PILOT,
                AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        return service.consultWeatherData(areaCode, day);
    }

    public Iterable<WeatherDataEntry> consultWeatherDataEntries(final String areaCode, final LocalDate day) {
        authz.ensureAuthenticatedUserHasAnyOf(
                AiControlRoles.WEATHER_PERSON,
                AiControlRoles.PILOT,
                AiControlRoles.FLIGHT_CONTROL_OPERATOR);
        return service.consultWeatherDataEntries(areaCode, day);
    }
}
