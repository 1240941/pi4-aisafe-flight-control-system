package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

public class AddWeatherDataToFlightPlanService {

    private final FlightPlanRepository flightPlanRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final AirControlAreaRepository areaRepository;
    private final DomainUserRepository domainUserRepository;

    public AddWeatherDataToFlightPlanService(
            final FlightPlanRepository flightPlanRepository,
            final WeatherDataRepository weatherDataRepository,
            final AirControlAreaRepository areaRepository,
            final DomainUserRepository domainUserRepository) {
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
        this.weatherDataRepository = Objects.requireNonNull(weatherDataRepository);
        this.areaRepository = Objects.requireNonNull(areaRepository);
        this.domainUserRepository = Objects.requireNonNull(domainUserRepository);
    }

    public FlightPlan addWeatherByReference(final String flightDesignator,
                                              final long weatherDataId,
                                              final String pilotEmail) {
        requirePilotEmail(pilotEmail);
        requireClearance(pilotEmail);
        if (weatherDataId <= 0) {
            throw new IllegalArgumentException("weather data id must be positive");
        }
        final FlightPlan plan = requireOwnPlan(flightDesignator, pilotEmail);
        final WeatherData weather = weatherDataRepository.findById(weatherDataId)
                .orElseThrow(() -> new IllegalArgumentException("weather data not found"));
        weather.validate();
        return persistUpdatedPlan(plan.voidTestDueToWeatherChange().associateWeatherDataId(weatherDataId));
    }

    public FlightPlan addWeatherInline(final String flightDesignator,
                                       final String areaCode,
                                       final LocalDateTime observationDateTime,
                                       final double windDirection,
                                       final double windSpeed,
                                       final String pilotEmail) {
        requirePilotEmail(pilotEmail);
        requireClearance(pilotEmail);
        final String normalizedArea = requireNonBlank(areaCode, "area code");
        if (observationDateTime == null) {
            throw new IllegalArgumentException("observation date/time must not be null");
        }
        if (areaRepository.findByAreaCode(normalizedArea).isEmpty()) {
            throw new IllegalArgumentException("air control area not found");
        }
        final FlightPlan plan = requireOwnPlan(flightDesignator, pilotEmail);
        final WeatherData weather = new WeatherData(
                observationDateTime, windDirection, windSpeed, normalizedArea, pilotEmail.trim());
        weather.validate();
        final long weatherDataId = weatherDataRepository.saveReturningId(weather);
        return persistUpdatedPlan(plan.voidTestDueToWeatherChange().associateWeatherDataId(weatherDataId));
    }

    private FlightPlan persistUpdatedPlan(final FlightPlan plan) {
        return flightPlanRepository.saveRegistered(plan);
    }

    private FlightPlan requireOwnPlan(final String flightDesignator, final String pilotEmail) {
        final String normalizedDesignator = requireNonBlank(flightDesignator, "flight designator")
                .toUpperCase(Locale.ROOT);
        final FlightPlan plan = flightPlanRepository.findRegisteredByFlightDesignator(normalizedDesignator)
                .orElseThrow(() -> new IllegalArgumentException("flight plan not found"));
        if (!plan.pilotEmail().equalsIgnoreCase(pilotEmail.trim())) {
            throw new IllegalArgumentException("flight plan does not belong to you");
        }
        return plan;
    }

    private void requireClearance(final String pilotEmail) {
        if (!domainUserRepository.hasValidSecurityClearanceForUserEmail(pilotEmail.trim())) {
            throw new IllegalArgumentException("active security clearance is required");
        }
    }

    private static void requirePilotEmail(final String pilotEmail) {
        if (pilotEmail == null || pilotEmail.isBlank()) {
            throw new IllegalArgumentException("pilot email is required");
        }
    }

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
