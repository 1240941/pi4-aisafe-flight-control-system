package eapli.aicontrol.persistence.impl.inmemory;

import eapli.aicontrol.flightplanmanagement.application.FlightPlanRepositoryProvider;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.application.DeactivateFlightRouteService;
import eapli.aicontrol.flightroutemanagement.application.FlightRouteRepositoryProvider;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.AirTransportCompanyCollaborator;
import eapli.aicontrol.usermanagement.domain.DomainClock;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepositoryProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeactivateFlightRouteIntegrationTest {

    private FlightRouteRepository routes;
    private FlightPlanRepository flightPlans;
    private DomainUserRepository users;
    private DeactivateFlightRouteService service;

    @BeforeEach
    void setUp() {
        DomainClock.setClock(Clock.fixed(LocalDate.of(2026, 6, 1).atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC));
        routes = FlightRouteRepositoryProvider.get();
        flightPlans = FlightPlanRepositoryProvider.get();
        users = DomainUserRepositoryProvider.get();
        if (flightPlans instanceof InMemoryFlightPlanRepository inMemory) {
            inMemory.clearRegisteredForTests();
        }
        service = new DeactivateFlightRouteService(routes, flightPlans, users);
        users.save(new AirTransportCompanyCollaborator(
                new UserEmail("atcc@alsafe.com"), "ATCC", new PhoneNumber("+351900000002"),
                new SecurityClearance(LocalDate.of(2027, 1, 1)), new SkillsAssessment(LocalDate.of(2026, 1, 1)),
                UserStatus.ACTIVE, "ALSafe", "Dispatcher"));
        routes.save(new FlightRoute("AL201", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
    }

    @AfterEach
    void tearDown() {
        DomainClock.reset();
    }

    @Test
    void schedulesDeactivationThroughInMemoryRepositories() {
        final FlightRoute updated = service.deactivateRouteForMyCompany(
                "AL201", LocalDate.of(2026, 9, 1), "atcc@alsafe.com");
        assertEquals(RouteStatus.DEACTIVATION_SCHEDULED, updated.status());
        assertEquals(LocalDate.of(2026, 9, 1), updated.deactivationEffectiveDate().orElseThrow());
    }

    @Test
    void blocksWhenPlannedFlightExistsAfterDate() {
        routes.save(new FlightRoute("AL202", "ALSafe", "OPO", "LPPR", "VSE", "LPVZ"));
        flightPlans.saveRegistered(new FlightPlan("AL9001", "AL202", "CS-ALS01",
                LocalDateTime.of(2026, 10, 1, 8, 0), 1000, "pilot@alsafe.com",
                PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED));
        assertThrows(IllegalArgumentException.class, () ->
                service.deactivateRouteForMyCompany("AL202", LocalDate.of(2026, 9, 1), "atcc@alsafe.com"));
    }
}
