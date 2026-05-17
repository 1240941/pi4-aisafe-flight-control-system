package pt.isep.sem4pi.coreflightdsl.domain;

import pt.isep.sem4pi.coreflightdsl.ImportIssue;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Semantic validation for Core Flight DSL plans (US083 rules; used by US081 import).
 * All issues are collected in a single pass.
 */
public final class SemanticValidator {

    private static final double EPS = 1e-6;

    private SemanticValidator() {
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan) {
        return validate(plan, null);
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan, final Set<String> knownFlightIds) {
        final List<ImportIssue> issues = new ArrayList<>();
        final List<LegModel> legs = plan.legs();

        flightIdUniqueness(plan, knownFlightIds, issues);
        planDepartureTimeFormat(plan, issues);
        legInvariants(legs, issues);
        routeAndLegCoherence(legs, issues);
        airportFormats(legs, issues);
        segmentGeometry(legs, issues);
        legAirportChaining(legs, issues);
        noAirportVisitedTwice(legs, issues);

        return issues;
    }

    private static void flightIdUniqueness(final FlightPlanModel plan, final Set<String> knownFlightIds,
                                           final List<ImportIssue> issues) {
        if (knownFlightIds == null || knownFlightIds.isEmpty()) {
            return;
        }
        final boolean duplicate = knownFlightIds.stream()
                .filter(Objects::nonNull)
                .anyMatch(id -> id.equals(plan.flightId()));
        if (duplicate) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Flight identifier '" + plan.flightId() + "' is not unique in the system."));
        }
    }

    private static void planDepartureTimeFormat(final FlightPlanModel plan, final List<ImportIssue> issues) {
        plan.departureTimeRaw().ifPresent(raw -> {
            if (!raw.isBlank() && !isValidIsoDateTime(raw)) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "DEPARTURE_TIME: invalid calendar value "
                                + "(expected ISO-8601 local datetime, e.g. 2026-05-10T09:00:00): " + raw));
            }
        });
    }

    private static void legInvariants(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size(); i++) {
            final LegModel leg = legs.get(i);
            final int legIndex = i + 1;
            if (leg.departureAirport().equalsIgnoreCase(leg.arrivalAirport())) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIndex + ": departure and arrival airports must differ."));
            }
            if (leg.segments().isEmpty()) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIndex + ": at least one segment is required."));
            }
            if (leg.fuel().quantity().value() <= 0) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIndex + ": fuel quantity must be strictly positive."));
            }
        }
    }

    private static void routeAndLegCoherence(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size(); i++) {
            final LegModel leg = legs.get(i);
            final int legIndex = i + 1;
            if (!leg.route().originAirport().equalsIgnoreCase(leg.departureAirport())) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIndex + ": route origin must match leg departure airport."));
            }
            if (!leg.route().destinationAirport().equalsIgnoreCase(leg.arrivalAirport())) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIndex + ": route destination must match leg arrival airport."));
            }
        }
    }

    private static void airportFormats(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel leg : legs) {
            checkAirportCode(legIdx, "departure", leg.departureAirport(), issues);
            checkAirportCode(legIdx, "arrival", leg.arrivalAirport(), issues);
            checkAirportCode(legIdx, "route origin", leg.route().originAirport(), issues);
            checkAirportCode(legIdx, "route destination", leg.route().destinationAirport(), issues);
            legIdx++;
        }
    }

    private static void checkAirportCode(final int legIdx, final String role, final String code,
                                         final List<ImportIssue> issues) {
        final String c = code.toUpperCase(Locale.ROOT);
        if (!(c.length() == 3 || c.length() == 4) || !c.chars().allMatch(Character::isLetter)) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Leg " + legIdx + " " + role
                            + ": airport code must be IATA (3 letters) or ICAO (4 letters): " + code));
        }
    }

    private static void segmentGeometry(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel leg : legs) {
            int segIdx = 1;
            for (final SegmentModel segment : leg.segments()) {
                final int legNum = legIdx;
                final int segmentNum = segIdx;
                if (segment.from().altitude().value() < 0 || segment.to().altitude().value() < 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legNum + " segment " + segmentNum + ": altitudes must be non-negative."));
                }
                if (samePoint(segment.from(), segment.to())) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legNum + " segment " + segmentNum
                                    + ": segment start and end coordinates must differ."));
                }
                segment.corridorWidth().ifPresent(width -> {
                    if (width.value() <= 0) {
                        issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                                "Leg " + legNum + " segment " + segmentNum + ": width must be strictly positive."));
                    }
                });
                segment.windDirectionDegrees().ifPresent(deg -> {
                    if (deg < 0 || deg > 360) {
                        issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                                "Leg " + legNum + " segment " + segmentNum
                                        + ": wind direction must be between 0 and 360 degrees."));
                    }
                });
                segment.windSpeed().ifPresent(speed -> {
                    if (speed.value() <= 0) {
                        issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                                "Leg " + legNum + " segment " + segmentNum
                                        + ": wind speed must be strictly positive."));
                    }
                });
                segIdx++;
            }
            legIdx++;
        }
    }

    private static void legAirportChaining(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size() - 1; i++) {
            if (!legs.get(i).arrivalAirport().equalsIgnoreCase(legs.get(i + 1).departureAirport())) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + " arrival airport must match leg " + (i + 2) + " departure airport."));
            }
        }
    }

    private static void noAirportVisitedTwice(final List<LegModel> legs, final List<ImportIssue> issues) {
        final List<String> sequence = new ArrayList<>();
        for (int i = 0; i < legs.size(); i++) {
            final LegModel leg = legs.get(i);
            if (i == 0) {
                sequence.add(leg.departureAirport().toUpperCase(Locale.ROOT));
            }
            sequence.add(leg.arrivalAirport().toUpperCase(Locale.ROOT));
        }
        final Set<String> seen = new LinkedHashSet<>();
        for (final String airport : sequence) {
            if (!seen.add(airport)) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Airport " + airport + " cannot be visited twice in the same flight."));
            }
        }
    }

    private static boolean samePoint(final Waypoint a, final Waypoint b) {
        return Math.abs(a.latitude() - b.latitude()) < EPS
                && Math.abs(a.longitude() - b.longitude()) < EPS
                && Math.abs(a.altitude().value() - b.altitude().value()) < EPS;
    }

    private static boolean isValidIsoDateTime(final String raw) {
        try {
            LocalDateTime.parse(raw.trim());
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
