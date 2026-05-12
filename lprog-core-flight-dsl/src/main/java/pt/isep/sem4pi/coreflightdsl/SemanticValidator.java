package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.SegmentModel;
import pt.isep.sem4pi.coreflightdsl.domain.Waypoint;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Semantic rules from Project Requirements V2a §3.4.5 (all issues collected in one run).
 */
public final class SemanticValidator {

    private static final double EPS = 1e-6;

    private SemanticValidator() {
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan) {
        final List<ImportIssue> issues = new ArrayList<>();
        final List<LegModel> legs = plan.legs();

        legInvariants(legs, issues);
        routeAndLegCoherence(legs, issues);
        airportFormats(legs, issues);
        numericPositivity(legs, issues);
        segmentGeometry(legs, issues);
        departureTimeFormat(legs, issues);
        legAirportChaining(legs, issues);
        departureTimeOrdering(legs, issues);
        noAirportVisitedTwice(legs, issues);

        return issues;
    }

    private static void departureTimeFormat(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size(); i++) {
            final OptionalTime ot = parseTime(legs.get(i).departureTimeRaw());
            if (ot.error != null) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + " DEPARTURE_TIME: " + ot.error));
            }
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

    private static void departureTimeOrdering(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size() - 1; i++) {
            final OptionalTime t1 = parseTime(legs.get(i).departureTimeRaw());
            final OptionalTime t2 = parseTime(legs.get(i + 1).departureTimeRaw());
            if (t1.datetime != null && t2.datetime != null && !t2.datetime.isAfter(t1.datetime)) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 2) + " departure time must be after leg " + (i + 1)
                                + " departure time when both use ISO-8601 local datetimes."));
            }
        }
    }

    private static void noAirportVisitedTwice(final List<LegModel> legs, final List<ImportIssue> issues) {
        final List<String> sequence = new ArrayList<>();
        for (int i = 0; i < legs.size(); i++) {
            final LegModel l = legs.get(i);
            if (i == 0) {
                sequence.add(l.departureAirport().toUpperCase(Locale.ROOT));
            }
            sequence.add(l.arrivalAirport().toUpperCase(Locale.ROOT));
        }
        final Set<String> seen = new LinkedHashSet<>();
        for (final String ap : sequence) {
            if (!seen.add(ap)) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Airport " + ap + " cannot be visited twice in the same flight."));
            }
        }
    }

    private static void legInvariants(final List<LegModel> legs, final List<ImportIssue> issues) {
        for (int i = 0; i < legs.size(); i++) {
            final LegModel l = legs.get(i);
            if (l.departureAirport().equalsIgnoreCase(l.arrivalAirport())) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": departure and arrival airports must differ."));
            }
            if (l.segments().isEmpty()) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": at least one segment is required."));
            }
        }
    }

    private static void routeAndLegCoherence(final List<LegModel> legs, final List<ImportIssue> issues) {
        final LegModel first = legs.getFirst();
        final LegModel last = legs.getLast();
        if (!first.route().originAirport().equalsIgnoreCase(first.departureAirport())) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Route origin must match the first leg's departure airport."));
        }
        if (!last.route().destinationAirport().equalsIgnoreCase(last.arrivalAirport())) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Route destination must match the last leg's arrival airport."));
        }
    }

    private static void airportFormats(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel l : legs) {
            checkAirportCode(legIdx, "departure", l.departureAirport(), issues);
            checkAirportCode(legIdx, "arrival", l.arrivalAirport(), issues);
            checkAirportCode(legIdx, "route origin", l.route().originAirport(), issues);
            checkAirportCode(legIdx, "route destination", l.route().destinationAirport(), issues);
            legIdx++;
        }
    }

    private static void checkAirportCode(final int legIdx, final String role, final String code,
                                         final List<ImportIssue> issues) {
        final String c = code.toUpperCase(Locale.ROOT);
        if (!(c.length() == 3 || c.length() == 4) || !c.chars().allMatch(Character::isLetter)) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Leg " + legIdx + " " + role + ": airport code must be IATA (3 letters) or ICAO (4 letters): "
                            + code));
        }
    }

    private static void numericPositivity(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel l : legs) {
            if (l.fuel().quantity().value() <= 0) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIdx + ": fuel quantity must be strictly positive."));
            }
            int segIdx = 1;
            for (final SegmentModel s : l.segments()) {
                if (s.from().altitude().value() <= 0 || s.to().altitude().value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx + ": altitudes must be positive (§3.4.5)."));
                }
                if (s.corridorWidth().value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx + ": width must be strictly positive."));
                }
                if (s.windSpeed().value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx + ": wind speed must be strictly positive."));
                }
                if (s.windDirectionDegrees() < 0 || s.windDirectionDegrees() > 360) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx
                                    + ": wind direction must be between 0 and 360 degrees."));
                }
                segIdx++;
            }
            legIdx++;
        }
    }

    private static void segmentGeometry(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel l : legs) {
            int segIdx = 1;
            for (final SegmentModel s : l.segments()) {
                if (samePoint(s.from(), s.to())) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx
                                    + ": segment start and end coordinates must differ."));
                }
                segIdx++;
            }
            legIdx++;
        }
    }

    private static boolean samePoint(final Waypoint a, final Waypoint b) {
        return Math.abs(a.latitude() - b.latitude()) < EPS
                && Math.abs(a.longitude() - b.longitude()) < EPS
                && Math.abs(a.altitude().value() - b.altitude().value()) < EPS;
    }

    private record OptionalTime(LocalDateTime datetime, String error) {
    }

    private static OptionalTime parseTime(final java.util.Optional<String> raw) {
        if (raw.isEmpty() || raw.get().isBlank()) {
            return new OptionalTime(null, null);
        }
        final String s = raw.get().trim();
        try {
            return new OptionalTime(LocalDateTime.parse(s), null);
        } catch (DateTimeParseException ex) {
            return new OptionalTime(null, "invalid calendar value (expected ISO-8601 local datetime, e.g. "
                    + "2026-05-10T09:00): " + ex.getMessage());
        }
    }

}
