package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.application.RegisterWeatherDataService;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDateTime;

/**
 * Seeds sample weather observations after air control areas exist (US041), following the same approach as
 * {@link AircraftModelBootstrapper} / {@link EngineModelBootstrapper}: uses the application service, not the UI controller,
 * so no interactive session is required.
 */
public class WeatherDataBootstrapper {

    private static final String SAMPLE_AREA_CODE = "PT_NORTH";
    /** Must match {@link UserBootstrapper} weather person email. */
    private static final String WEATHER_PERSON_EMAIL = "weather@aicontrol.local";

    private final WeatherDataRepository weatherRepository = WeatherDataRepositoryProvider.get();
    private final RegisterWeatherDataService service = new RegisterWeatherDataService(weatherRepository,
            AirControlAreaRepositoryProvider.get());

    /**
     * Inserts one demo row when the weather table is still empty; otherwise does nothing.
     *
     * @return {@code false} only on unexpected persistence failures
     */
    public boolean execute() {
        try {
            if (weatherRepository.findAll().iterator().hasNext()) {
                return true;
            }
            service.registerWeatherData(SAMPLE_AREA_CODE, LocalDateTime.of(2026, 1, 15, 12, 0), 270.0, 8.5,
                    WEATHER_PERSON_EMAIL);
            return true;
        } catch (final IllegalArgumentException ex) {
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }
}
