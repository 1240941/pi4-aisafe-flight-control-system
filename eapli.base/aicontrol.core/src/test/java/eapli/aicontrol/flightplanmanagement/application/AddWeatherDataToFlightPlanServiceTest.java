package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AddWeatherDataToFlightPlanServiceTest {

    private static final String DESIGNATOR = "AI9001";
    private static final String PILOT = "pilot@alsafe.com";

    private FlightPlanRepository planRepo;
    private WeatherDataRepository weatherRepo;
    private AirControlAreaRepository areaRepo;
    private DomainUserRepository userRepo;
    private AddWeatherDataToFlightPlanService service;

    @BeforeEach
    void setUp() {
        planRepo = mock(FlightPlanRepository.class);
        weatherRepo = mock(WeatherDataRepository.class);
        areaRepo = mock(AirControlAreaRepository.class);
        userRepo = mock(DomainUserRepository.class);
        service = new AddWeatherDataToFlightPlanService(planRepo, weatherRepo, areaRepo, userRepo);
    }

    @Test
    void addWeatherByReferenceForOwnTestedPlan() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        final FlightPlan plan = testedPlan();
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(plan));
        when(weatherRepo.findById(7L)).thenReturn(Optional.of(sampleWeather()));
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final FlightPlan result = service.addWeatherByReference(DESIGNATOR, 7L, PILOT);

        assertEquals(PlanStatus.DRAFT, result.status());
        assertEquals(PlanTestStatus.VOIDED_BY_WEATHER, result.testStatus());
        assertEquals(List.of(7L), result.weatherDataIds());
        verify(planRepo).saveRegistered(any());
    }

    @Test
    void addWeatherInlinePersistsObservationAndUpdatesPlan() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(draftPlan()));
        when(areaRepo.findByAreaCode("PT_NORTH")).thenReturn(Optional.of(mock(AirControlArea.class)));
        when(weatherRepo.saveReturningId(any())).thenReturn(99L);
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final FlightPlan result = service.addWeatherInline(
                DESIGNATOR, "PT_NORTH", LocalDateTime.of(2026, 6, 1, 10, 0), 270, 5.5, PILOT);

        assertEquals(List.of(99L), result.weatherDataIds());
        verify(weatherRepo).saveReturningId(any());
    }

    @Test
    void rejectsWithoutSecurityClearance() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(false);
        assertThrows(IllegalArgumentException.class,
                () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
        verify(planRepo, never()).saveRegistered(any());
    }

    @Test
    void rejectsWhenPlanNotFound() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
    }

    @Test
    void rejectsWhenPlanBelongsToOtherPilot() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(DESIGNATOR, "AI101", "CS-ALS01", LocalDateTime.now(), 100,
                        "other@alsafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
        assertThrows(IllegalArgumentException.class,
                () -> service.addWeatherByReference(DESIGNATOR, 1L, PILOT));
    }

    @Test
    void rejectsUnknownWeatherReference() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(draftPlan()));
        when(weatherRepo.findById(5L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
                () -> service.addWeatherByReference(DESIGNATOR, 5L, PILOT));
    }

    @Test
    void rejectsUnknownAreaForInlineWeather() {
        when(userRepo.hasValidSecurityClearanceForUserEmail(PILOT)).thenReturn(true);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(draftPlan()));
        when(areaRepo.findByAreaCode("XX")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.addWeatherInline(
                DESIGNATOR, "XX", LocalDateTime.now(), 180, 3.0, PILOT));
    }

    private static FlightPlan draftPlan() {
        return new FlightPlan(DESIGNATOR, "AI101", "CS-ALS01", LocalDateTime.now(), 100,
                PILOT, PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED);
    }

    private static FlightPlan testedPlan() {
        return new FlightPlan(DESIGNATOR, "AI101", "CS-ALS01", LocalDateTime.now(), 100,
                PILOT, PlanStatus.VALIDATED, PlanTestStatus.TESTED);
    }

    private static WeatherData sampleWeather() {
        return new WeatherData(LocalDateTime.of(2026, 6, 1, 9, 0), 270, 5.0, "PT_NORTH", "wx@alsafe.com");
    }
}
