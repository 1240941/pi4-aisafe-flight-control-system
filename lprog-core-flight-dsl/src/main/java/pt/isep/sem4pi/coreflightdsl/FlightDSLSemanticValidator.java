package pt.isep.sem4pi.coreflightdsl;

import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.ImportPhase;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.SegmentModel;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * US083 semantic rules on {@link FlightPlanModel}: flight-id uniqueness, fuel, times, airports, width/wind.
 */
public final class FlightDSLSemanticValidator {

    private FlightDSLSemanticValidator() {
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan) {
        return validate(plan, null);
    }

    public static List<ImportIssue> validate(final FlightPlanModel plan, final Set<String> knownFlightIds) {
        final List<ImportIssue> issues = new ArrayList<>();
        flightIdUniqueness(plan, knownFlightIds, issues);
        plan.departureTimeRaw().ifPresent(raw -> {
            if (!raw.isBlank() && !isValidIsoDateTime(raw)) {
                issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                        "DEPARTURE_TIME: invalid calendar value "
                                + "(expected ISO-8601 local datetime, e.g. 2026-05-10T09:00): " + raw));
            }
        });
        for (int i = 0; i < plan.legs().size(); i++) {
            validateLeg(plan.legs().get(i), i + 1, issues);
        }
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

    private static void validateLeg(final LegModel leg, final int legIndex, final List<ImportIssue> issues) {
        checkAirport(legIndex, "departure", leg.departureAirport(), issues);
        checkAirport(legIndex, "arrival", leg.arrivalAirport(), issues);
        checkAirport(legIndex, "route origin", leg.route().originAirport(), issues);
        checkAirport(legIndex, "route destination", leg.route().destinationAirport(), issues);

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

        for (int segIdx = 1; segIdx <= leg.segments().size(); segIdx++) {
            final SegmentModel segment = leg.segments().get(segIdx - 1);
            final int segmentIndex = segIdx;
            segment.corridorWidth().ifPresent(width -> {
                if (width.value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIndex + " segment " + segmentIndex + ": width must be strictly positive."));
                }
            });
            segment.windSpeed().ifPresent(speed -> {
                if (speed.value() <= 0) {
                    issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                            "Leg " + legIndex + " segment " + segmentIndex + ": wind speed must be strictly positive."));
                }
            });
        }
    }

    private static void checkAirport(final int legIndex, final String role, final String code,
                                     final List<ImportIssue> issues) {
        final String c = code.toUpperCase(Locale.ROOT);
        if (!(c.length() == 3 || c.length() == 4) || !c.chars().allMatch(Character::isLetter)) {
            issues.add(new ImportIssue(ImportPhase.SEMANTIC, 0, 0,
                    "Leg " + legIndex + " " + role
                            + ": airport code must be IATA (3 letters) or ICAO (4 letters): " + code));
        }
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
