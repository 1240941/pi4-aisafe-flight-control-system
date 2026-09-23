package eapli.aicontrol.weatherdatamanagement.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WeatherValueObjectsTest {

    @Test
    void areaCodeRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new AreaCode(null));
    }

    @Test
    void weatherPersonEmailRejectsNullAndMalformed() {
        assertThrows(IllegalArgumentException.class, () -> new WeatherPersonEmail(null));
        assertThrows(IllegalArgumentException.class, () -> new WeatherPersonEmail("   "));
        assertThrows(IllegalArgumentException.class, () -> new WeatherPersonEmail("nohost@"));
        assertThrows(IllegalArgumentException.class, () -> new WeatherPersonEmail("@nodomain"));
    }

    @Test
    void valueObjectEqualsAndHashCode() {
        final var d1 = new WindDirectionDegrees(90);
        final var d2 = new WindDirectionDegrees(90);
        final var d3 = new WindDirectionDegrees(91);
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);

        final var s1 = new WindSpeedMetersPerSecond(2);
        final var s2 = new WindSpeedMetersPerSecond(2);
        assertEquals(s1, s2);

        final var a1 = new AreaCode("X");
        final var a2 = new AreaCode("X");
        assertEquals(a1, a2);

        final var od1 = new ObservationDate(LocalDateTime.MIN);
        final var od2 = new ObservationDate(LocalDateTime.MIN);
        assertEquals(od1, od2);

        final var e1 = new WeatherPersonEmail("A@B.CO");
        final var e2 = new WeatherPersonEmail("a@b.co");
        assertEquals(e1, e2);
    }

    @Test
    void weatherDataExposesValueObjectAccessors() {
        final LocalDateTime when = LocalDateTime.of(2026, 1, 2, 3, 4);
        final var date = new ObservationDate(when);
        final var dir = new WindDirectionDegrees(0);
        final var spd = new WindSpeedMetersPerSecond(0.1);
        final var area = new AreaCode("Z1");
        final var email = new WeatherPersonEmail("z@z.z");
        final WeatherData data = new WeatherData(date, dir, spd, area, email);

        assertEquals(date, data.observationDate());
        assertEquals(dir, data.windDirectionDegrees());
        assertEquals(spd, data.windSpeedMetersPerSecond());
        assertEquals(area, data.areaCodeVO());
        assertEquals(email, data.weatherPersonEmailVO());
    }
}
