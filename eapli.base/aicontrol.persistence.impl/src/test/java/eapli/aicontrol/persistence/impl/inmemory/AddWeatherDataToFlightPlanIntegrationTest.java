package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.application.AddWeatherDataToFlightPlanService;
import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.DomainClock;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.application.WeatherDataRepositoryProvider;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import eapli.aicontrol.aircontrolareamanagement.application.AirControlAreaRepositoryProvider;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddWeatherDataToFlightPlanIntegrationTest {

    private FlightPlanRepository plans;
    private WeatherDataRepository weather;
    private DomainUserRepository users;
    private AirControlAreaRepository areas;
    private AddWeatherDataToFlightPlanService service;

    @BeforeEach
    void setUp() {
        DomainClock.setClock(Clock.fixed(LocalDate.of(2026, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
        plans = FlightPlanRepositoryProvider.get();
        weather = WeatherDataRepositoryProvider.get();
        users = DomainUserRepositoryProvider.get();
        areas = AirControlAreaRepositoryProvider.get();
        if (plans instanceof InMemoryFlightPlanRepository inMemoryPlans) {
            inMemoryPlans.clearRegisteredForTests();
        }
        if (weather instanceof InMemoryWeatherDataRepository inMemoryWeather) {
            inMemoryWeather.clearForTests();
        }
        service = new AddWeatherDataToFlightPlanService(plans, weather, areas, users);
        users.save(new AirTransportCompanyCollaborator(
                new UserEmail("pilot@alsafe.com"), "Pilot", new PhoneNumber("+351900000003"),
                new SecurityClearance(LocalDate.of(2027, 1, 1)), new SkillsAssessment(LocalDate.of(2026, 1, 1)),
                UserStatus.ACTIVE, "ALSafe", "Captain"));
        plans.saveRegistered(new FlightPlan(
                "AI9001", "AI101", "CS-ALS01", LocalDateTime.of(2026, 7, 1, 8, 0), 1000,
                "pilot@alsafe.com", PlanStatus.VALIDATED, PlanTestStatus.TESTED));
    }

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    void addsWeatherReferenceThroughInMemoryRepositories() {
        final long weatherId = weather.saveReturningId(new WeatherData(
                LocalDateTime.of(2026, 6, 1, 9, 0), 270, 5.0, "PT_NORTH", "wx@alsafe.com"));
        final FlightPlan updated = service.addWeatherByReference("AI9001", weatherId, "pilot@alsafe.com");
        assertEquals(List.of(weatherId), updated.weatherDataIds());
        assertEquals(PlanStatus.DRAFT, updated.status());
        assertEquals(PlanTestStatus.VOIDED_BY_WEATHER, updated.testStatus());
        assertEquals(List.of(weatherId),
                plans.findRegisteredByFlightDesignator("AI9001").orElseThrow().weatherDataIds());
    }
}
