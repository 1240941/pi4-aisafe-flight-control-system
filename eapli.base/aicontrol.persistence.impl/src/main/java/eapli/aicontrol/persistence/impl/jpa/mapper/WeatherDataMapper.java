package eapli.aicontrol.persistence.impl.jpa.mapper;

import eapli.aicontrol.persistence.impl.jpa.dto.WeatherDataDTO;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;

public final class WeatherDataMapper {

    private WeatherDataMapper() {
    }

    public static WeatherData toDomain(final WeatherDataDTO dto) {
        if (dto == null) {
            return null;
        }
        if (dto.dataSourceId() == null || dto.dataSourceId().isBlank()) {
            return new WeatherData(
                    dto.observationAt(),
                    dto.windDirectionDeg(),
                    dto.windSpeedMps(),
                    dto.areaCode(),
                    dto.weatherPersonEmail());
        }
        return new WeatherData(
                dto.observationAt(),
                dto.windDirectionDeg(),
                dto.windSpeedMps(),
                dto.areaCode(),
                dto.weatherPersonEmail(),
                dto.dataSourceId());
    }

    public static WeatherDataDTO toDto(final WeatherData data) {
        if (data == null) {
            return null;
        }
        return new WeatherDataDTO(
                data.areaCode(),
                data.date(),
                data.windDirection(),
                data.windSpeed(),
                data.weatherPersonEmail(),
                data.dataSourceId().orElse(null));
    }
}
