package eapli.aicontrol.weatherdatamanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherDataDomainTest {

    @Test
    void valueObjectsRejectInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new AreaCode(" "));
        assertThrows(IllegalArgumentException.class, () -> new WindDirectionDegrees(-1));
        assertThrows(IllegalArgumentException.class, () -> new WindDirectionDegrees(361));
        assertThrows(IllegalArgumentException.class, () -> new WindSpeedMetersPerSecond(0));
        assertThrows(IllegalArgumentException.class, () -> new WeatherPersonEmail("invalid"));
        assertThrows(NullPointerException.class, () -> new ObservationDate(null));
    }

    @Test
    void weatherDataStoresNormalizedValuesAndAccessors() {
        final LocalDateTime when = LocalDateTime.of(2026, 5, 11, 10, 30);
        final WeatherData data = new WeatherData(when, 180, 12.5, " PT_NORTH ", "WX@alsafe.com");

        assertEquals(when, data.date());
        assertEquals(180.0, data.windDirection());
        assertEquals(12.5, data.windSpeed());
        assertEquals("PT_NORTH", data.areaCode());
        assertEquals("wx@alsafe.com", data.weatherPersonEmail());
        assertTrue(data.dataSourceId().isEmpty());
        data.validate();
    }

    @Test
    void weatherDataStoresOptionalDataSourceIdWhenProvided() {
        final WeatherData data = new WeatherData(
                LocalDateTime.of(2026, 5, 11, 10, 30),
                180,
                12.5,
                "PT_NORTH",
                "WX@alsafe.com",
                "HAPPY_WEATHER");

        assertEquals("HAPPY_WEATHER", data.dataSourceId().orElseThrow());
    }

    @Test
    void weatherDataRejectsNullValueObjects() {
        final ObservationDate date = new ObservationDate(LocalDateTime.now());
        final WindDirectionDegrees dir = new WindDirectionDegrees(90);
        final WindSpeedMetersPerSecond spd = new WindSpeedMetersPerSecond(1.0);
        final AreaCode area = new AreaCode("A1");
        final WeatherPersonEmail email = new WeatherPersonEmail("x@y.com");

        assertThrows(NullPointerException.class, () -> new WeatherData(null, dir, spd, area, email));
        assertThrows(NullPointerException.class, () -> new WeatherData(date, null, spd, area, email));
        assertThrows(NullPointerException.class, () -> new WeatherData(date, dir, null, area, email));
        assertThrows(NullPointerException.class, () -> new WeatherData(date, dir, spd, null, email));
        assertThrows(NullPointerException.class, () -> new WeatherData(date, dir, spd, area, null));
    }
}
