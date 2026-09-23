package eapli.aicontrol.app.backoffice.console.infrastructure.bootstrap;

import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.application.RegisterWeatherDataService;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Seeds sample weather observations after air control areas exist (US041), following the same approach as
 * {@link AircraftModelBootstrapper} / {@link EngineModelBootstrapper}: uses the application service, not the UI controller,
 * so no interactive session is required.
 */
public class WeatherDataBootstrapper {

    /** Must match {@link UserBootstrapper} weather person email. */
    private static final String WEATHER_PERSON_EMAIL = "weather@aicontrol.local";

    /** Arrival area for bootstrap route AI101 (OPO → VSE; VSE is seeded in PT_NORTH). */
    private static final String US085_ARRIVAL_AREA = "PT_NORTH";

    /** Departure day of {@link Us085DemoBootstrapper} registered plan. */
    private static final LocalDate US085_DEPARTURE_DAY = LocalDate.of(2026, 6, 15);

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
            seedIfAbsent("PT_NORTH", LocalDateTime.of(2026, 1, 15, 12, 0), 270.0, 8.5);
            seedIfAbsent(US085_ARRIVAL_AREA, US085_DEPARTURE_DAY.atTime(9, 0), 270.0, 8.5);
            return true;
        } catch (final Exception ex) {
            return false;
        }
    }

    private void seedIfAbsent(
            final String areaCode,
            final LocalDateTime observationTime,
            final double windDirection,
            final double windSpeed) {
        if (weatherRepository.findEntriesByAreaCodeAndDay(areaCode, observationTime.toLocalDate()).iterator()
                .hasNext()) {
            return;
        }
        try {
            service.registerWeatherData(areaCode, observationTime, windDirection, windSpeed, WEATHER_PERSON_EMAIL);
        } catch (final IllegalArgumentException ex) {
            // idempotent bootstrap
        }
    }
}
