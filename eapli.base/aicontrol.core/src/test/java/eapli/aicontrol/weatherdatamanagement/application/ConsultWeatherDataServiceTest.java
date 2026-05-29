package eapli.aicontrol.weatherdatamanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConsultWeatherDataServiceTest {

  @Test
  void consultReturnsRowsForKnownAreaAndDay() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);
    final LocalDate day = LocalDate.of(2026, 5, 11);
    final WeatherData morning = new WeatherData(
        LocalDateTime.of(2026, 5, 11, 9, 0), 200, 15, "PT_NORTH", "wx@alsafe.com");
    final WeatherData afternoon = new WeatherData(
        LocalDateTime.of(2026, 5, 11, 14, 30), 180, 12, "PT_NORTH", "wx@alsafe.com");

    when(areaRepo.findByAreaCode("PT_NORTH"))
        .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of(morning, afternoon));

    final Iterable<WeatherData> result = service.consultWeatherData("PT_NORTH", day);

    assertEquals(List.of(morning, afternoon), result);
    verify(weatherRepo).findByAreaCodeAndDay("PT_NORTH", day);
  }

  @Test
  void consultReturnsEmptyListWhenNoRowsForDay() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);
    final LocalDate day = LocalDate.of(2026, 5, 12);

    when(areaRepo.findByAreaCode("PT_NORTH"))
        .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of());

    final Iterable<WeatherData> result = service.consultWeatherData("PT_NORTH", day);

    assertTrue(result.spliterator().getExactSizeIfKnown() == 0 || !result.iterator().hasNext());
    verify(weatherRepo).findByAreaCodeAndDay("PT_NORTH", day);
  }

  @Test
  void consultRejectsUnknownArea() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);

    when(areaRepo.findByAreaCode("UNKNOWN")).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () ->
        service.consultWeatherData("UNKNOWN", LocalDate.of(2026, 5, 11)));
    verify(weatherRepo, never()).findByAreaCodeAndDay(any(), any());
  }

  @Test
  void consultRejectsBlankAreaCode() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);

    assertThrows(IllegalArgumentException.class, () ->
        service.consultWeatherData("  ", LocalDate.of(2026, 5, 11)));
    verify(weatherRepo, never()).findByAreaCodeAndDay(any(), any());
  }

  @Test
  void consultRejectsNullDay() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);

    assertThrows(IllegalArgumentException.class, () ->
        service.consultWeatherData("PT_NORTH", null));
    verify(weatherRepo, never()).findByAreaCodeAndDay(any(), any());
  }

  @Test
  void consultTrimsAreaCodeBeforeLookup() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);
    final ConsultWeatherDataService service = new ConsultWeatherDataService(weatherRepo, areaRepo);
    final LocalDate day = LocalDate.of(2026, 5, 11);

    when(areaRepo.findByAreaCode("PT_NORTH"))
        .thenReturn(Optional.of(new AirControlArea("PT_NORTH", 1, 1, 2, 2, 0)));
    when(weatherRepo.findByAreaCodeAndDay("PT_NORTH", day)).thenReturn(List.of());

    service.consultWeatherData("  PT_NORTH  ", day);

    verify(weatherRepo).findByAreaCodeAndDay("PT_NORTH", day);
  }

  @Test
  void constructorRejectsNullDependencies() {
    final WeatherDataRepository weatherRepo = mock(WeatherDataRepository.class);
    final AirControlAreaRepository areaRepo = mock(AirControlAreaRepository.class);

    assertThrows(NullPointerException.class, () -> new ConsultWeatherDataService(null, areaRepo));
    assertThrows(NullPointerException.class, () -> new ConsultWeatherDataService(weatherRepo, null));
  }
}
