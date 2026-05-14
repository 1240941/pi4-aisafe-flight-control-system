package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.DimensionalValue;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.ProfileRow;
import pt.isep.sem4pi.coreflightdsl.domain.SegmentModel;
import pt.isep.sem4pi.coreflightdsl.domain.Waypoint;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Semantic rules (all issues collected in one run), aligned with JSON-shaped plans.
 */
public final class SemanticValidator {

    private static final double EPS = 1e-6;

    private SemanticValidator() {
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan) {
        final List<ImportIssue> issues = new ArrayList<>();
        final List<LegModel> legs = plan.legs();

        planDepartureTimeFormat(plan, issues);
        legInvariants(legs, issues);
        routeAndLegCoherence(legs, issues);
        airportFormats(legs, issues);
        fuelAndProfiles(legs, issues);
        segmentModesAndGeometry(legs, issues);
        legAirportChaining(legs, issues);
        noAirportVisitedTwice(legs, issues);

        return issues;
    }

    private static void planDepartureTimeFormat(final FlightPlanModel plan, final List<ImportIssue> issues) {
        if (plan.departureTimeRaw().isEmpty()) {
            return;
        }
        final String s = plan.departureTimeRaw().get().trim();
        if (parsePlanTime(s) == null) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "DEPARTURE_TIME: expected ISO-8601 local datetime (e.g. 2026-05-10T09:00:00) or time HH:mm (e.g. 09:00): "
                            + s));
        }
    }

    /** @return epoch millis for ordering, or null if unparsable */
    private static Long parsePlanTime(final String s) {
        try {
            return LocalDateTime.parse(s).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (DateTimeParseException ignored) {
            // try HH:mm only (JSON sample)
        }
        try {
            final LocalTime t = LocalTime.parse(s, DateTimeFormatter.ISO_LOCAL_TIME);
            return t.toSecondOfDay() * 1000L;
        } catch (DateTimeParseException ignored) {
            return null;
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
            if (l.climbProfile().isEmpty()) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": Flight Profile must contain at least one Climb row."));
            }
            if (l.descendProfile().isEmpty()) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": Flight Profile must contain at least one Descend row."));
            }
            if (l.cruiseSpeed().isEmpty()) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + (i + 1) + ": Cruise speed is required."));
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

    private static void fuelAndProfiles(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel l : legs) {
            if (l.fuel().quantity().value() <= 0) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIdx + ": fuel quantity must be strictly positive."));
            }
            int rowIx = 1;
            for (final ProfileRow r : l.climbProfile()) {
                profileNumeric(legIdx, "Climb row " + rowIx, r, true, issues);
                rowIx++;
            }
            rowIx = 1;
            for (final ProfileRow r : l.descendProfile()) {
                profileNumeric(legIdx, "Descend row " + rowIx, r, false, issues);
                rowIx++;
            }
            if (l.cruiseSpeed().isPresent()) {
                final DimensionalValue cs = l.cruiseSpeed().get();
                if (cs.value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + ": cruise speed must be strictly positive."));
                }
            }
            legIdx++;
        }
    }

    private static void profileNumeric(final int legIdx, final String label, final ProfileRow r,
                                       final boolean climb, final List<ImportIssue> issues) {
        if (r.altitude().value() < 0) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Leg " + legIdx + " " + label + ": altitude must be non-negative."));
        }
        if (r.speed().value() <= 0) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Leg " + legIdx + " " + label + ": speed must be strictly positive."));
        }
        if (climb) {
            if (r.rate().value() <= 0) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIdx + " " + label + ": rate of climb must be strictly positive."));
            }
        } else {
            if (r.rate().value() >= 0) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "Leg " + legIdx + " " + label + ": rate of descent must be negative."));
            }
        }
    }

    private static void segmentModesAndGeometry(final List<LegModel> legs, final List<ImportIssue> issues) {
        int legIdx = 1;
        for (final LegModel l : legs) {
            int segIdx = 1;
            for (final SegmentModel s : l.segments()) {
                final String m = s.mode().trim().toLowerCase(Locale.ROOT);
                if (!m.equals("climb") && !m.equals("cruise") && !m.equals("descend")) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx
                                    + ": MODE must be climb, cruise, or descend (JSON Flight Profile)."));
                }
                if (s.from().altitude().value() < 0 || s.to().altitude().value() < 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIdx + " segment " + segIdx + ": altitudes must be non-negative."));
                }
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
}
