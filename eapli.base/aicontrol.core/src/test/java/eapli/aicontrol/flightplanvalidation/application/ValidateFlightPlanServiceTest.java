package eapli.aicontrol.flightplanvalidation.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftType;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.domain.AirportCoordinates;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.domain.OperationalStatus;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.ports.CPhysicsValidationAdapter;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationInput;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.domain.PilotStatus;
import eapli.aicontrol.usermanagement.domain.PhoneNumber;
import eapli.aicontrol.usermanagement.domain.SecurityClearance;
import eapli.aicontrol.usermanagement.domain.SkillsAssessment;
import eapli.aicontrol.usermanagement.domain.UserEmail;
import eapli.aicontrol.usermanagement.domain.UserStatus;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherData;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ValidateFlightPlanServiceTest {

    private static final String ROUTE = "AI101";
    private static final String COMPANY = "AISafe";
    private static final String DESIGNATOR = "AI0801";
    private static final String AIRCRAFT = "CS-AIS01";
    private static final String PILOT = "pilot@aisafe.com";
    private static final String AREA = "PT_NORTH";

    private FlightPlanRepository planRepo;
    private FlightRouteRepository routeRepo;
    private FleetAircraftRepository fleetRepo;
    private AircraftModelRepository modelRepo;
    private AirportRepository airportRepo;
    private AirControlAreaRepository areaRepo;
    private WeatherDataRepository weatherRepo;
    private DomainUserRepository userRepo;
    private CPhysicsValidationAdapter physicsAdapter;
    private ValidateFlightPlanService service;

    @BeforeEach
    void setUp() {
        planRepo = mock(FlightPlanRepository.class);
        routeRepo = mock(FlightRouteRepository.class);
        fleetRepo = mock(FleetAircraftRepository.class);
        modelRepo = mock(AircraftModelRepository.class);
        airportRepo = mock(AirportRepository.class);
        areaRepo = mock(AirControlAreaRepository.class);
        weatherRepo = mock(WeatherDataRepository.class);
        userRepo = mock(DomainUserRepository.class);
        physicsAdapter = mock(CPhysicsValidationAdapter.class);
        service = new ValidateFlightPlanService(
                planRepo, routeRepo, fleetRepo, modelRepo, airportRepo, areaRepo, weatherRepo, userRepo, physicsAdapter);
    }

    @Test
    void normalizesLegacyUserEmailSessionValue() {
        assertEquals("pilot@aisafe.com",
                ValidateFlightPlanService.normalizeEmail("UserEmail[address=pilot@aisafe.com]"));
    }

    @Test
    void rejectsUnknownRegisteredPlan() {
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.validate(DESIGNATOR, PILOT));
    }

    @Test
    void rejectsPilotOutsideOwnershipScope() {
        stubRegisteredPlan();
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ")));
        when(userRepo.findPilotByEmail("other@aisafe.com"))
                .thenReturn(Optional.of(samplePilot("other@aisafe.com", "OtherCo")));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, "other@aisafe.com");

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "OWNERSHIP_SCOPE".equals(i.code())));
    }

    @Test
    void failsWhenNoImportedDslPlanExists() {
        stubRegisteredPlan();
        stubRouteAndPilot();
        when(planRepo.findByFlightId(DESIGNATOR)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "DATA_MISSING".equals(i.code())));
    }

    @Test
    void rejectsBlankDesignator() {
        assertThrows(IllegalArgumentException.class, () -> service.validate("  ", PILOT));
    }

    @Test
    void rejectsUnregisteredPilotActor() {
        stubRegisteredPlan();
        stubRouteAndPilot();
        when(userRepo.findPilotByEmail(PILOT)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "AUTHORIZATION".equals(i.code())));
    }

    @Test
    void allowsSameCompanyPilotEvenWhenNotAssigned() {
        stubRegisteredPlan();
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ")));
        when(userRepo.findPilotByEmail("colleague@aisafe.com"))
                .thenReturn(Optional.of(samplePilot("colleague@aisafe.com", COMPANY)));
        when(planRepo.findByFlightId(DESIGNATOR)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, "colleague@aisafe.com");

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "DATA_MISSING".equals(i.code())));
    }

    @Test
    void failsWhenImportedPlanHasNoSourcePath() {
        stubRegisteredPlan();
        stubRouteAndPilot();
        when(planRepo.findByFlightId(DESIGNATOR)).thenReturn(Optional.of(
                new ImportedFlightPlan(DESIGNATOR, "regular", 1, "OPO", "MAD", Optional.empty())));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("source file path")));
    }

    @Test
    void failsWhenFuelExceedsModelCapacity(@TempDir final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("plan.flight");
        Files.writeString(dslFile, minimalValidPlan());

        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(
                        DESIGNATOR, ROUTE, AIRCRAFT,
                        LocalDateTime.of(2026, 6, 15, 10, 30),
                        50_000.0, PILOT, PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
        stubRouteAndPilot();
        stubImportedPlan(dslFile);
        stubFleetAndModel();
        stubAirportAndArea();
        stubWeather(LocalDate.of(2026, 6, 15));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "SAFETY_FUEL".equals(i.code())));
    }

    @Test
    void failsWhenValidatedPlanWeatherContextIsStale(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        stubFleetAndModel();
        stubAirportAndArea();
        stubWeather(LocalDate.of(2026, 6, 15));

        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(
                        DESIGNATOR, ROUTE, AIRCRAFT,
                        LocalDateTime.of(2026, 6, 15, 10, 30),
                        4200.0, PILOT, PlanStatus.VALIDATED, PlanTestStatus.TESTED, List.of(99L))));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "WEATHER_STALE".equals(i.code())));
    }

    @Test
    void failsWhenProfileAltitudeExceedsServiceCeiling(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        when(fleetRepo.findByRegistrationAndCompany(AIRCRAFT, COMPANY)).thenReturn(Optional.of(
                new FleetAircraft(AIRCRAFT, COMPANY, "737-800", "Boeing", 189,
                        LocalDate.of(2015, 1, 1), OperationalStatus.ACTIVE,
                        "PT", "CFM56-7B", "CFM International", 189, 0, 0)));
        when(modelRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(
                new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                        189, 20_000, 5_000, 40_000, 79_000, 66_000,
                        0.35, 0.02, 125, 8_000, 830, List.of())));
        stubAirportAndArea();

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> "SAFETY_ALTITUDE".equals(i.code())));
    }

    @Test
    void failsWhenWeatherDataMissing(@TempDir final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("plan.flight");
        Files.writeString(dslFile, minimalValidPlan());

        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(dslFile);
        stubFleetAndModel();
        stubAirportAndArea();
        when(weatherRepo.findEntriesByAreaCodeAndDay(AREA, LocalDate.of(2026, 6, 15))).thenReturn(List.of());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("No weather data")));
    }

    @Test
    void marksPlanTestedWhenPhysicsFails(@TempDir final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("plan.flight");
        Files.writeString(dslFile, minimalValidPlan());

        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(dslFile);
        stubFleetAndModel();
        stubAirportAndArea();
        stubWeather(LocalDate.of(2026, 6, 15));
        when(physicsAdapter.testFlight(any(PhysicsValidationInput.class)))
                .thenReturn(PhysicsValidationResult.failure(List.of(
                        ValidationIssue.of("PHYSICS_FAIL", "sim failed", "PHYSICS_FEASIBILITY"))));
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        verify(planRepo).saveRegistered(any());
    }

    @Test
    void failsWhenRouteIsMissing() {
        stubRegisteredPlan();
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Flight route not found")));
    }

    @Test
    void failsWhenAircraftNotInCompanyFleet(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        when(fleetRepo.findByRegistrationAndCompany(AIRCRAFT, COMPANY)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Aircraft not found")));
    }

    @Test
    void failsWhenAircraftModelMissing(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        stubFleetAndModel();
        when(modelRepo.findByNameAndManufacturer(anyString(), anyString())).thenReturn(Optional.empty());
        when(modelRepo.ofIdentity(anyString())).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Aircraft model not found")));
    }

    @Test
    void failsWhenPilotNotCertifiedForModel(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        stubFleetAndModel();
        when(userRepo.findPilotByEmail(PILOT)).thenReturn(Optional.of(samplePilot(PILOT, COMPANY, "A320")));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("not certified")));
    }

    @Test
    void failsWhenFuelBelowDestinationMinimum(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(
                        DESIGNATOR, ROUTE, AIRCRAFT,
                        LocalDateTime.of(2026, 6, 15, 10, 30),
                        100.0, PILOT, PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
        stubFleetAndModel();
        stubAirportAndArea();

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("below destination minimum fuel")));
    }

    @Test
    void failsWhenArrivalAirportUnknown(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        stubFleetAndModel();
        when(airportRepo.findAll()).thenReturn(List.of());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Arrival airport not found")));
    }

    @Test
    void failsWhenAirControlAreaUnknown(@TempDir final Path tempDir) throws Exception {
        stubThroughDslGate(tempDir);
        stubFleetAndModel();
        stubAirportAndArea();
        when(areaRepo.findByAreaCode(AREA)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Air control area not found")));
    }

    @Test
    void failsWhenDslFileIsInvalid(@TempDir final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("bad.flight");
        Files.writeString(dslFile, "flight BROKEN regular { leg {");
        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(dslFile);

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.scope().startsWith("DSL_")));
    }

    @Test
    void failsWhenDslSourceFileCannotBeRead(@TempDir final Path tempDir) throws Exception {
        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(tempDir.resolve("missing.flight"));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertFalse(report.ok());
        assertTrue(report.issues().stream().anyMatch(i -> i.message().contains("Unable to read DSL source file")));
    }

    @Test
    void allowsAssignedPilotEvenFromAnotherCompany(@TempDir final Path tempDir) throws Exception {
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(
                        DESIGNATOR, ROUTE, AIRCRAFT,
                        LocalDateTime.of(2026, 6, 15, 10, 30),
                        4200.0, "assigned@aisafe.com", PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ")));
        when(userRepo.findPilotByEmail("assigned@aisafe.com"))
                .thenReturn(Optional.of(samplePilot("assigned@aisafe.com", "OtherCo")));
        when(planRepo.findByFlightId(DESIGNATOR)).thenReturn(Optional.empty());

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, "assigned@aisafe.com");

        assertFalse(report.ok());
        assertTrue(report.issues().stream().noneMatch(i -> "OWNERSHIP_SCOPE".equals(i.code())));
    }

    @Test
    void validatesPlanWhenAllGatesPass(@TempDir final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("plan.flight");
        Files.writeString(dslFile, minimalValidPlan());

        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(dslFile);
        stubFleetAndModel();
        stubAirportAndArea();
        stubWeather(LocalDate.of(2026, 6, 15));
        when(physicsAdapter.testFlight(any(PhysicsValidationInput.class))).thenReturn(PhysicsValidationResult.success());
        when(planRepo.saveRegistered(any())).thenAnswer(inv -> inv.getArgument(0));

        final FlightPlanValidationReport report = service.validate(DESIGNATOR, PILOT);

        assertTrue(report.ok());
        assertTrue(report.updatedPlan().isPresent());
        assertEquals(PlanStatus.VALIDATED, report.updatedPlan().orElseThrow().status());
        assertEquals(PlanTestStatus.TESTED, report.updatedPlan().orElseThrow().testStatus());
        assertEquals(List.of(42L), report.updatedPlan().orElseThrow().weatherDataIds());
        verify(physicsAdapter).testFlight(any(PhysicsValidationInput.class));
    }

    private void stubRegisteredPlan() {
        when(planRepo.findRegisteredByFlightDesignator(DESIGNATOR)).thenReturn(Optional.of(
                new FlightPlan(
                        DESIGNATOR, ROUTE, AIRCRAFT,
                        LocalDateTime.of(2026, 6, 15, 10, 30),
                        4200.0, PILOT, PlanStatus.DRAFT, PlanTestStatus.NOT_TESTED)));
    }

    private void stubRouteAndPilot() {
        when(routeRepo.findByRouteName(ROUTE)).thenReturn(Optional.of(
                new FlightRoute(ROUTE, COMPANY, "OPO", "LPPR", "VSE", "LPVZ")));
        when(userRepo.findPilotByEmail(PILOT)).thenReturn(Optional.of(samplePilot(PILOT, COMPANY)));
    }

    private void stubImportedPlan(final Path dslFile) {
        when(planRepo.findByFlightId(DESIGNATOR)).thenReturn(Optional.of(
                new ImportedFlightPlan(DESIGNATOR, "regular", 1, "OPO", "MAD", Optional.of(dslFile.toString()))));
        when(planRepo.knownFlightIds()).thenReturn(Set.of(DESIGNATOR));
    }

    private void stubFleetAndModel() {
        when(fleetRepo.findByRegistrationAndCompany(AIRCRAFT, COMPANY)).thenReturn(Optional.of(
                new FleetAircraft(AIRCRAFT, COMPANY, "737-800", "Boeing", 189,
                        LocalDate.of(2015, 1, 1), OperationalStatus.ACTIVE,
                        "PT", "CFM56-7B", "CFM International", 189, 0, 0)));
        when(modelRepo.findByNameAndManufacturer("737-800", "Boeing")).thenReturn(Optional.of(
                new AircraftModel("737-800", "Boeing", AircraftType.PASSENGER,
                        189, 20_000, 5_000, 40_000, 79_000, 66_000,
                        0.35, 0.02, 125, 12_500, 830, List.of())));
    }

    private void stubAirportAndArea() {
        when(airportRepo.findAll()).thenReturn(List.of(
                new Airport("Viseu", "Viseu", "VSE", "LPVZ",
                        new AirportCoordinates(40.7, -7.9), 600, AREA)));
        when(areaRepo.findByAreaCode(AREA)).thenReturn(Optional.of(
                new AirControlArea(AREA, 1, 1, 2, 2, 500)));
    }

    private void stubWeather(final LocalDate day) {
        final WeatherData data = new WeatherData(
                LocalDateTime.of(2026, 6, 15, 9, 0),
                180, 10, AREA, "wx@aisafe.com", "wx-bootstrap");
        when(weatherRepo.findEntriesByAreaCodeAndDay(AREA, day)).thenReturn(List.of(
                new WeatherDataEntry(42L, data)));
    }

    private void stubThroughDslGate(final Path tempDir) throws Exception {
        final Path dslFile = tempDir.resolve("plan.flight");
        Files.writeString(dslFile, minimalValidPlan());
        stubRegisteredPlan();
        stubRouteAndPilot();
        stubImportedPlan(dslFile);
    }

    private static Pilot samplePilot(final String email, final String company) {
        return samplePilot(email, company, "737-800");
    }

    private static Pilot samplePilot(final String email, final String company, final String certifiedModel) {
        return new Pilot(
                new UserEmail(email),
                "Pilot",
                new PhoneNumber("+351900000000"),
                new SecurityClearance(LocalDate.now().plusYears(1)),
                new SkillsAssessment(LocalDate.now().minusMonths(1)),
                UserStatus.ACTIVE,
                company,
                "Captain",
                List.of(certifiedModel),
                PilotStatus.ACTIVE);
    }

    private static String minimalValidPlan() {
        return """
                flight AI0801 regular {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                }
                """;
    }
}
