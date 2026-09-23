package eapli.aicontrol.flightplanvalidation.application;

import eapli.aicontrol.aircontrolareamanagement.domain.AirControlArea;
import eapli.aicontrol.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aicontrol.aircraftmodelmanagement.domain.AircraftModel;
import eapli.aicontrol.aircraftmodelmanagement.repositories.AircraftModelRepository;
import eapli.aicontrol.airportmanagement.domain.Airport;
import eapli.aicontrol.airportmanagement.repositories.AirportRepository;
import eapli.aicontrol.fleetmanagement.domain.FleetAircraft;
import eapli.aicontrol.fleetmanagement.repositories.FleetAircraftRepository;
import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.ImportedFlightPlan;
import eapli.aicontrol.flightplanmanagement.domain.PlanStatus;
import eapli.aicontrol.flightplanmanagement.domain.PlanTestStatus;
import eapli.aicontrol.flightplanmanagement.repositories.FlightPlanRepository;
import eapli.aicontrol.flightplanvalidation.domain.FlightPlanValidationReport;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.infrastructure.FlightPlanSimulatorJsonWriter;
import eapli.aicontrol.flightplanvalidation.ports.CPhysicsValidationAdapter;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationInput;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;
import eapli.aicontrol.flightroutemanagement.repositories.FlightRouteRepository;
import eapli.aicontrol.usermanagement.domain.Pilot;
import eapli.aicontrol.usermanagement.repositories.DomainUserRepository;
import eapli.aicontrol.weatherdatamanagement.domain.WeatherDataEntry;
import eapli.aicontrol.weatherdatamanagement.repositories.WeatherDataRepository;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportResult;
import pt.isep.sem4pi.coreflightdsl.FlightPlanImportService;
import pt.isep.sem4pi.coreflightdsl.ImportIssue;
import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * US085 — orchestrates validation gates for a registered flight plan.
 */
public class ValidateFlightPlanService {

    private final FlightPlanRepository flightPlanRepository;
    private final FlightRouteRepository flightRouteRepository;
    private final FleetAircraftRepository fleetAircraftRepository;
    private final AircraftModelRepository aircraftModelRepository;
    private final AirportRepository airportRepository;
    private final AirControlAreaRepository airControlAreaRepository;
    private final WeatherDataRepository weatherDataRepository;
    private final DomainUserRepository domainUserRepository;
    private final CPhysicsValidationAdapter physicsAdapter;

    public ValidateFlightPlanService(
            final FlightPlanRepository flightPlanRepository,
            final FlightRouteRepository flightRouteRepository,
            final FleetAircraftRepository fleetAircraftRepository,
            final AircraftModelRepository aircraftModelRepository,
            final AirportRepository airportRepository,
            final AirControlAreaRepository airControlAreaRepository,
            final WeatherDataRepository weatherDataRepository,
            final DomainUserRepository domainUserRepository,
            final CPhysicsValidationAdapter physicsAdapter) {
        this.flightPlanRepository = Objects.requireNonNull(flightPlanRepository);
        this.flightRouteRepository = Objects.requireNonNull(flightRouteRepository);
        this.fleetAircraftRepository = Objects.requireNonNull(fleetAircraftRepository);
        this.aircraftModelRepository = Objects.requireNonNull(aircraftModelRepository);
        this.airportRepository = Objects.requireNonNull(airportRepository);
        this.airControlAreaRepository = Objects.requireNonNull(airControlAreaRepository);
        this.weatherDataRepository = Objects.requireNonNull(weatherDataRepository);
        this.domainUserRepository = Objects.requireNonNull(domainUserRepository);
        this.physicsAdapter = Objects.requireNonNull(physicsAdapter);
    }

    public FlightPlanValidationReport validate(final String flightDesignator, final String pilotEmail) {
        final String designator = requireNonBlank(flightDesignator, "flight designator");
        final String normalizedPilotEmail = normalizeEmail(requireNonBlank(pilotEmail, "pilot email"));

        final FlightPlan plan = flightPlanRepository.findRegisteredByFlightDesignator(designator)
                .orElseThrow(() -> new IllegalArgumentException("registered flight plan not found"));

        final List<ValidationIssue> issues = new ArrayList<>();
        Optional<WeatherSnapshot> weatherSnapshot = Optional.empty();

        final FlightRoute route = flightRouteRepository.findByRouteName(plan.routeName())
                .orElse(null);
        if (route == null) {
            issues.add(ValidationIssue.of("DATA_MISSING", "Flight route not found: " + plan.routeName(), "DATA_MISSING"));
            return failureReport(designator, issues, weatherSnapshot);
        }

        final Pilot actor = resolvePilot(normalizedPilotEmail, issues);
        if (actor == null) {
            return failureReport(designator, issues, weatherSnapshot);
        }
        if (!hasOwnership(plan, route, actor, issues)) {
            return failureReport(designator, issues, weatherSnapshot);
        }

        runDslGate(plan, issues);
        if (!issues.isEmpty()) {
            return failureReport(designator, issues, weatherSnapshot);
        }

        final FleetAircraft aircraft = fleetAircraftRepository
                .findByRegistrationAndCompany(plan.aircraftRegistration(), route.companyName())
                .orElse(null);
        if (aircraft == null) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Aircraft not found in route company fleet: " + plan.aircraftRegistration(),
                    "DATA_MISSING"));
            return failureReport(designator, issues, weatherSnapshot);
        }

        final AircraftModel model = aircraftModelRepository
                .findByNameAndManufacturer(aircraft.modelName(), aircraft.manufacturerName())
                .or(() -> aircraftModelRepository.ofIdentity(aircraft.modelName()))
                .orElse(null);
        if (model == null) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Aircraft model not found: " + aircraft.modelName(),
                    "DATA_MISSING"));
            return failureReport(designator, issues, weatherSnapshot);
        }

        runAircraftConsistencyGate(plan, actor, aircraft, model, issues);
        runFuelAndAltitudeGate(plan, route, model, issues);
        weatherSnapshot = runWeatherGate(plan, route, issues);
        if (!issues.isEmpty()) {
            return failureReport(designator, issues, weatherSnapshot);
        }

        final PhysicsValidationResult physicsResult = runPhysicsGate(plan, route);
        issues.addAll(physicsResult.issues());
        if (!physicsResult.ok()) {
            final FlightPlan tested = plan.withStatus(plan.status(), PlanTestStatus.TESTED);
            flightPlanRepository.saveRegistered(tested);
            return failureReport(designator, issues, weatherSnapshot);
        }

        FlightPlan validated = plan.withStatus(PlanStatus.VALIDATED, PlanTestStatus.TESTED);
        final long weatherDataId = weatherSnapshot.orElseThrow().weatherDataId();
        if (!validated.weatherDataIds().contains(weatherDataId)) {
            validated = validated.associateWeatherDataId(weatherDataId);
        }
        final FlightPlan saved = flightPlanRepository.saveRegistered(validated);
        return new FlightPlanValidationReport(
                true,
                designator,
                Instant.now(),
                weatherSnapshot.map(WeatherSnapshot::label),
                List.of(),
                Optional.of(saved));
    }

    private Pilot resolvePilot(final String pilotEmail, final List<ValidationIssue> issues) {
        final Optional<Pilot> pilot = domainUserRepository.findPilotByEmail(pilotEmail);
        if (pilot.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "AUTHORIZATION",
                    "Authenticated user is not a registered pilot.",
                    "AUTHORIZATION"));
            return null;
        }
        return pilot.get();
    }

    private boolean hasOwnership(
            final FlightPlan plan,
            final FlightRoute route,
            final Pilot actor,
            final List<ValidationIssue> issues) {
        final boolean assigned = plan.pilotEmail().equalsIgnoreCase(actor.email().address());
        final boolean sameCompany = route.companyName().equalsIgnoreCase(actor.companyName());
        if (assigned || sameCompany) {
            return true;
        }
        issues.add(ValidationIssue.of(
                "OWNERSHIP_SCOPE",
                "Pilot is not assigned to this plan and does not belong to the route company.",
                "OWNERSHIP_SCOPE"));
        return false;
    }

    private void runDslGate(final FlightPlan plan, final List<ValidationIssue> issues) {
        final Optional<ImportedFlightPlan> imported = flightPlanRepository.findByFlightId(plan.flightDesignator());
        if (imported.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "No imported DSL flight plan linked to designator " + plan.flightDesignator() + ".",
                    "DSL_SEMANTIC"));
            return;
        }

        final Optional<String> sourcePath = imported.get().sourcePath();
        if (sourcePath.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Imported flight plan has no source file path for DSL re-validation.",
                    "DSL_SEMANTIC"));
            return;
        }

        final Set<String> knownIds = new HashSet<>(flightPlanRepository.knownFlightIds());
        knownIds.remove(plan.flightDesignator());

        try {
            final FlightPlanImportResult result = FlightPlanImportService.importFromPath(
                    Path.of(sourcePath.get()), knownIds);
            if (result.ok()) {
                return;
            }
            for (final ImportIssue issue : result.issues()) {
                issues.add(mapImportIssue(issue));
            }
        } catch (final IOException ex) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Unable to read DSL source file: " + ex.getMessage(),
                    "DSL_SEMANTIC"));
        }
    }

    private static ValidationIssue mapImportIssue(final ImportIssue issue) {
        final String scope = switch (issue.phase()) {
            case LEXICAL -> "DSL_LEXICAL";
            case SYNTACTIC -> "DSL_SYNTACTIC";
            case SEMANTIC -> "DSL_SEMANTIC";
        };
        final String location = issue.hasPosition()
                ? "line " + issue.line() + ":" + issue.column() + " — "
                : "";
        return ValidationIssue.of(scope, location + issue.message(), scope);
    }

    private void runAircraftConsistencyGate(
            final FlightPlan plan,
            final Pilot actor,
            final FleetAircraft aircraft,
            final AircraftModel model,
            final List<ValidationIssue> issues) {
        if (plan.fuelLoad() > model.maxFuelCapacity()) {
            issues.add(ValidationIssue.of(
                    "SAFETY_FUEL",
                    "Fuel load exceeds aircraft model capacity (" + model.maxFuelCapacity() + " kg).",
                    "SAFETY_FUEL"));
        }
        final boolean certified = actor.certifiedAircraftModelIds().stream()
                .anyMatch(id -> id.equalsIgnoreCase(aircraft.modelName()));
        if (!certified) {
            issues.add(ValidationIssue.of(
                    "AUTHORIZATION",
                    "Pilot is not certified for aircraft model " + aircraft.modelName() + ".",
                    "AUTHORIZATION"));
        }
    }

    private void runFuelAndAltitudeGate(
            final FlightPlan plan,
            final FlightRoute route,
            final AircraftModel model,
            final List<ValidationIssue> issues) {
        final Optional<Airport> arrivalAirport = findAirportByIata(route.arrivalIata());
        if (arrivalAirport.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Arrival airport not found: " + route.arrivalIata(),
                    "SAFETY_FUEL"));
            return;
        }

        final Optional<AirControlArea> area = airControlAreaRepository
                .findByAreaCode(arrivalAirport.get().airControlAreaId());
        if (area.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Air control area not found: " + arrivalAirport.get().airControlAreaId(),
                    "SAFETY_FUEL"));
            return;
        }

        final double minFuel = area.get().minFuelAtArrival();
        if (plan.fuelLoad() < minFuel) {
            issues.add(ValidationIssue.of(
                    "SAFETY_FUEL",
                    "Fuel load is below destination minimum fuel at arrival (" + minFuel + " kg).",
                    "SAFETY_FUEL"));
        }

        if (model.serviceCeiling() <= 0) {
            issues.add(ValidationIssue.of(
                    "SAFETY_ALTITUDE",
                    "Aircraft model service ceiling is not configured.",
                    "SAFETY_ALTITUDE"));
            return;
        }

        if (FlightPlanSimulatorJsonWriter.MAX_PROFILE_ALTITUDE_METERS > model.serviceCeiling()) {
            issues.add(ValidationIssue.of(
                    "SAFETY_ALTITUDE",
                    "Planned simulator profile altitude ("
                            + FlightPlanSimulatorJsonWriter.MAX_PROFILE_ALTITUDE_METERS
                            + " m) exceeds aircraft service ceiling ("
                            + model.serviceCeiling() + " m).",
                    "SAFETY_ALTITUDE"));
        }
    }

    private Optional<WeatherSnapshot> runWeatherGate(
            final FlightPlan plan,
            final FlightRoute route,
            final List<ValidationIssue> issues) {
        final Optional<Airport> arrivalAirport = findAirportByIata(route.arrivalIata());
        if (arrivalAirport.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "Arrival airport not found for weather lookup: " + route.arrivalIata(),
                    "WEATHER_STALE"));
            return Optional.empty();
        }

        final LocalDate day = plan.departureDateTime().toLocalDate();
        final String areaCode = arrivalAirport.get().airControlAreaId();
        final List<WeatherDataEntry> rows = new ArrayList<>();
        for (final WeatherDataEntry row : weatherDataRepository.findEntriesByAreaCodeAndDay(areaCode, day)) {
            rows.add(row);
        }
        if (rows.isEmpty()) {
            issues.add(ValidationIssue.of(
                    "DATA_MISSING",
                    "No weather data for area " + areaCode + " on " + day + ".",
                    "WEATHER_STALE"));
            return Optional.empty();
        }

        final WeatherDataEntry entry = rows.getFirst();
        if (plan.status() == PlanStatus.VALIDATED
                && !plan.weatherDataIds().isEmpty()
                && !plan.weatherDataIds().contains(entry.id())) {
            issues.add(ValidationIssue.of(
                    "WEATHER_STALE",
                    "Weather context changed since the plan was validated; re-test required.",
                    "WEATHER_STALE"));
            return Optional.empty();
        }

        final String label = entry.weatherData().dataSourceId()
                .or(() -> Optional.of(entry.weatherData().date().toString()))
                .orElse(String.valueOf(entry.id()));
        return Optional.of(new WeatherSnapshot(entry.id(), label));
    }

    private PhysicsValidationResult runPhysicsGate(final FlightPlan plan, final FlightRoute route) {
        Path workDir = null;
        try {
            workDir = Files.createTempDirectory("us085-sim-");
            final Path json = FlightPlanSimulatorJsonWriter.write(plan, route, workDir);
            return physicsAdapter.testFlight(new PhysicsValidationInput(workDir, json));
        } catch (final IOException ex) {
            return PhysicsValidationResult.failure(List.of(
                    ValidationIssue.of(
                            "SIMULATOR_IO_ERROR",
                            "Unable to prepare simulator input: " + ex.getMessage(),
                            "PHYSICS_FEASIBILITY")));
        } finally {
            if (workDir != null) {
                deleteQuietly(workDir);
            }
        }
    }

    private Optional<Airport> findAirportByIata(final String iata) {
        for (final Airport airport : airportRepository.findAll()) {
            if (airport.iataCode().equalsIgnoreCase(iata)) {
                return Optional.of(airport);
            }
        }
        return Optional.empty();
    }

    private static FlightPlanValidationReport failureReport(
            final String designator,
            final List<ValidationIssue> issues,
            final Optional<WeatherSnapshot> weatherSnapshot) {
        return new FlightPlanValidationReport(
                false,
                designator,
                Instant.now(),
                weatherSnapshot.map(WeatherSnapshot::label),
                List.copyOf(issues),
                Optional.empty());
    }

    private record WeatherSnapshot(long weatherDataId, String label) {
    }

    private static String requireNonBlank(final String value, final String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    /** Accepts plain emails and legacy {@code UserEmail[address=...]} session values. */
    static String normalizeEmail(final String email) {
        final String trimmed = email.trim();
        final String prefix = "UserEmail[address=";
        if (trimmed.startsWith(prefix) && trimmed.endsWith("]")) {
            return trimmed.substring(prefix.length(), trimmed.length() - 1);
        }
        return trimmed;
    }

    private static void deleteQuietly(final Path dir) {
        try {
            try (var walk = Files.walk(dir)) {
                walk.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (final IOException ignored) {
                        // best effort cleanup of temp dir
                    }
                });
            }
        } catch (final IOException ignored) {
            // best effort
        }
    }
}
