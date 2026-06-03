package eapli.aicontrol.persistence.impl.jpa;

import eapli.aicontrol.persistence.impl.jpa.mapper.WeatherDataMapper;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherDataMapperTest {

    @Test
    void mapsDomainToDtoAndBackWithDataSource() {
        final WeatherData domain = new WeatherData(
                LocalDateTime.of(2026, 5, 11, 10, 0),
                140.0, 8.4, "PT_NORTH", "weather@aicontrol.local", "SRC-1");

        final WeatherData roundTrip = WeatherDataMapper.toDomain(WeatherDataMapper.toDto(domain));

        assertEquals(domain.areaCode(), roundTrip.areaCode());
        assertTrue(roundTrip.dataSourceId().isPresent());
        assertEquals("SRC-1", roundTrip.dataSourceId().orElseThrow());
    }
}
