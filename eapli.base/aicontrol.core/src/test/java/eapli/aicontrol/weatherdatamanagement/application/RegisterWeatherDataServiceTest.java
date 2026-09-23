package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterWeatherDataServiceTest {

    @Test
    void registerWeatherDataSavesWhenAreaExistsAndDataValid() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataService service = new RegisterWeatherDataService(weatherRepo, areaRepo);
        final LocalDateTime when = LocalDateTime.of(2026, 5, 11, 9, 0);

        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
        when(weatherRepo.save(any(WeatherData.class))).thenAnswer(inv -> inv.getArgument(0));

        final WeatherData result = service.registerWeatherData("PT_NORTH", when, 120, 10.2, "wx@aisafe.com");

        assertSame(when, result.date());
        verify(weatherRepo).save(any(WeatherData.class));
    }

    @Test
    void registerWeatherDataRejectsInvalidWindDirection() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataService service = new RegisterWeatherDataService(weatherRepo, areaRepo);

        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));

        assertThrows(IllegalArgumentException.class, () -> service.registerWeatherData(
                "PT_NORTH", LocalDateTime.now(), 400, 5, "wx@aisafe.com"));
        verify(weatherRepo, never()).save(any());
    }

    @Test
    void registerWeatherDataRejectsNonPositiveWindSpeed() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataService service = new RegisterWeatherDataService(weatherRepo, areaRepo);

        when(areaRepo.findByAreaCode("PT_NORTH"))
                .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));

        assertThrows(IllegalArgumentException.class, () -> service.registerWeatherData(
                "PT_NORTH", LocalDateTime.now(), 90, 0, "wx@aisafe.com"));
        verify(weatherRepo, never()).save(any());
    }

    @Test
    void registerWeatherDataRejectsUnknownArea() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
        final RegisterWeatherDataService service = new RegisterWeatherDataService(weatherRepo, areaRepo);

        when(areaRepo.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.registerWeatherData(
                "UNKNOWN", LocalDateTime.now(), 90, 5, "wx@aisafe.com"));
        verify(weatherRepo, never()).save(any());
    }

    @Test
    void constructorRejectsNullDependencies() {
        final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
        final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

        assertThrows(NullPointerException.class, () -> new RegisterWeatherDataService(null, areaRepo));
        assertThrows(NullPointerException.class, () -> new RegisterWeatherDataService(weatherRepo, null));
    }
}
