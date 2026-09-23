package eapli.aicontrol.flightplanmanagement.application;

import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.domain.RouteStatus;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegisterFlightPlanServiceTest {

    private static final String ROUTE = "AI101";
    private static final String COMPANY = "AISafe";
    private static final String AIRCRAFT = "CS-AIS01";

    private FlightPlanRepository planRepo;
    private FlightRouteRepository routeRepo;
    private FleetAircraftRepository fleetRepo;
    private DomainUserRepository userRepo;
    private RegisterFlightPlanService service;

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new RegisterFlightPlanService(null, routeRepo, fleetRepo, userRepo));
        assertThrows(NullPointerException.class,
                () -> new RegisterFlightPlanService(planRepo, null, fleetRepo, userRepo));
        assertThrows(NullPointerException.class,
                () -> new RegisterFlightPlanService(planRepo, routeRepo, null, userRepo));
        assertThrows(NullPointerException.class,
                () -> new RegisterFlightPlanService(planRepo, routeRepo, fleetRepo, null));
    }

    @BeforeEach
    void setUp() {
        planRepo = mock(FlightPlanRepository.class);
        routeRepo = mock(FlightRouteRepository.class);
        fleetRepo = mock(FleetAircraftRepository.class);
        userRepo = mock(DomainUserRepository.class);
        service = new RegisterFlightPlanService(planRepo, routeRepo, fleetRepo, userRepo);
    }

    @Test
    void registerTrimsInputStrings() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(false);
        when(planRepo.existsByFlightId("AI0801")).thenReturn(false);
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        service.registerFlightPlan(
                "  " + ROUTE + "  ", "  AI0801  ", "  " + AIRCRAFT + "  ",
                LocalDateTime.now(), 1000, "  pilot@aisafe.com  ");

        verify(routeRepo).findByRouteName(ROUTE);
        verify(userRepo).findPilotByEmail("pilot@aisafe.com");
    }

    @Test
    void registerSavesDraftPlanWhenReferencesAreValid() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(false);
        when(planRepo.existsByFlightId("AI0801")).thenReturn(false);
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final LocalDateTime departure = LocalDateTime.of(2026, 6, 15, 10, 30);
        final FlightPlan saved = service.registerFlightPlan(
                ROUTE, "AI0801", AIRCRAFT, departure, 4200.0, "pilot@aisafe.com");

        assertEquals("AI0801", saved.flightDesignator());
        assertEquals(ROUTE, saved.routeName());
        assertEquals(PlanStatus.DRAFT, saved.status());
        assertEquals(PlanTestStatus.NOT_TESTED, saved.testStatus());
        verify(planRepo).saveRegistered(saved);
    }

    @Test
    void registerRejectsUnknownRoute() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
        verify(planRepo, never()).saveRegistered(any());
    }

    @Test
    void registerRejectsSuspendedRoute() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ", RouteStatus.SUSPENDED)));

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerRejectsDepartureOnOrAfterDeactivationDate() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ",
                        RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 9, 1))));
        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.of(2026, 9, 1, 10, 0), 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerAllowsDepartureBeforeDeactivationDate() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ",
                        RouteStatus.DEACTIVATION_SCHEDULED, LocalDate.of(2026, 9, 1))));
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(false);
        when(planRepo.existsByFlightId("AI0801")).thenReturn(false);
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                LocalDateTime.of(2026, 8, 31, 10, 0), 1000, "pilot@aisafe.com");

        verify(planRepo).saveRegistered(any());
    }

    @Test
    void registerRejectsUnknownAircraft() {
        stubActiveRoute();
        when(fleetRepo.findByRegistrationAndCompany("CS-UNK", COMPANY)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", "CS-UNK",
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerRejectsInactivePilot() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.INACTIVE);

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerRejectsPilotFromOtherCompany() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        final Pilot otherCompany = samplePilot("other@aisafe.com", "OtherCo", PilotStatus.ACTIVE);
        when(userRepo.findPilotByEmail("other@aisafe.com")).thenReturn(Optional.of(otherCompany));

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "other@aisafe.com"));
    }

    @Test
    void registerRejectsDuplicateDesignator() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerRejectsNullDeparture() {
        stubActiveRoute();
        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT, null, 1000, "pilot@aisafe.com"));
    }

    @Test
    void registerRejectsUnknownPilot() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        when(userRepo.findPilotByEmail("missing@aisafe.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "missing@aisafe.com"));
    }

    @Test
    void registerAllowsDesignatorLinkedToImportedFlightId() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(false);
        when(planRepo.existsByFlightId("AI0801")).thenReturn(true);
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final FlightPlan saved = service.registerFlightPlan(
                ROUTE, "AI0801", AIRCRAFT, LocalDateTime.now(), 1000, "pilot@aisafe.com");

        assertEquals("AI0801", saved.flightDesignator());
        verify(planRepo).saveRegistered(saved);
    }

    @Test
    void registerRejectsBlankRouteName() {
        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan("  ", "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 1000, "pilot@aisafe.com"));
        verify(routeRepo, never()).findByRouteName(any());
    }

    @Test
    void registerRejectsNonPositiveFuel() {
        stubActiveRoute();
        stubAircraft(AIRCRAFT);
        stubPilot("pilot@aisafe.com", PilotStatus.ACTIVE);
        when(planRepo.existsByFlightDesignator("AI0801")).thenReturn(false);
        when(planRepo.existsByFlightId("AI0801")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () ->
                service.registerFlightPlan(ROUTE, "AI0801", AIRCRAFT,
                        LocalDateTime.now(), 0, "pilot@aisafe.com"));
    }

    private void stubActiveRoute() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ")));
    }

    private void stubAircraft(final String registration) {
        when(fleetRepo.findByRegistrationAndCompany(registration, COMPANY)).thenReturn(Optional.of(
                new FleetAircraft(registration, COMPANY, "737-800", "Boeing", 189,
                        LocalDate.of(2015, 1, 1), OperationalStatus.ACTIVE,
                        "PT", "CFM56-7B", "CFM International", 189, 0, 0)));
    }

    private void stubPilot(final String email, final PilotStatus status) {
        when(userRepo.findPilotByEmail(email)).thenReturn(Optional.of(samplePilot(email, COMPANY, status)));
    }

    private static Pilot samplePilot(final String email, final String company, final PilotStatus status) {
        return new Pilot(
                new UserEmail(email),
                "Pilot",
                new PhoneNumber("+351900000000"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                company,
                "Captain",
                List.of("737-800"),
                status);
    }
}
