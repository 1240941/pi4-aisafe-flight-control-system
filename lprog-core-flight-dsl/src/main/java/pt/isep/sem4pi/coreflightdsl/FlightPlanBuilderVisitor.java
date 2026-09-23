package pt.isep.sem4pi.coreflightdsl;

import gen.CoreFlightDSLBaseVisitor;
import gen.CoreFlightDSLParser;
import pt.isep.sem4pi.coreflightdsl.domain.DimensionalValue;
import pt.isep.sem4pi.coreflightdsl.domain.FlightKind;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.FuelModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.RouteModel;
import pt.isep.sem4pi.coreflightdsl.domain.SegmentModel;
import pt.isep.sem4pi.coreflightdsl.domain.Waypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Visitor: builds {@link FlightPlanModel} from the Core Flight DSL parse tree (US120).
 */
public final class FlightPlanBuilderVisitor extends CoreFlightDSLBaseVisitor<Object> {

    @Override
    public FlightPlanModel visitFlightPlan(final CoreFlightDSLParser.FlightPlanContext ctx) {
        final String id = ctx.flightId.getText();
        final FlightKind kind = ctx.flightType().REGULAR() != null ? FlightKind.REGULAR : FlightKind.CHARTER;
        final List<LegModel> legs = new ArrayList<>();
        for (final CoreFlightDSLParser.LegContext leg : ctx.leg()) {
            legs.add(visitLeg(leg));
        }
        final Optional<String> depTime = firstLegDepartureTime(ctx);
        final Optional<String> routeDesignator = legs.isEmpty()
                ? Optional.empty()
                : Optional.of(legs.getFirst().route().originAirport() + "-"
                        + legs.getFirst().route().destinationAirport());
        return new FlightPlanModel(id, kind, routeDesignator, depTime, legs);
    }

    private static Optional<String> firstLegDepartureTime(final CoreFlightDSLParser.FlightPlanContext ctx) {
        for (final CoreFlightDSLParser.LegContext leg : ctx.leg()) {
            if (leg.depTime != null) {
                return Optional.of(dateTimeText(leg.depTime));
            }
        }
        return Optional.empty();
    }

    @Override
    public LegModel visitLeg(final CoreFlightDSLParser.LegContext ctx) {
        final List<SegmentModel> segments = new ArrayList<>();
        for (final CoreFlightDSLParser.SegmentContext segment : ctx.segment()) {
            segments.add(visitSegment(segment));
        }
        return new LegModel(
                airport(ctx.dep),
                airport(ctx.arr),
                new RouteModel(airport(ctx.origin), airport(ctx.destination)),
                List.of(),
                List.of(),
                Optional.empty(),
                segments,
                new FuelModel(new DimensionalValue(
                        Double.parseDouble(ctx.fuelQty.getText()),
                        ctx.unit.getText())));
    }

    @Override
    public SegmentModel visitSegment(final CoreFlightDSLParser.SegmentContext ctx) {
        final List<CoreFlightDSLParser.SignedNumberContext> signed = ctx.signedNumber();
        final List<CoreFlightDSLParser.SegmentUnitContext> units = ctx.segmentUnit();
        final var numerics = ctx.NUMERIC();

        final Waypoint from = waypoint(signed.get(0), signed.get(1), signed.get(2), units.get(0));
        final Waypoint to = waypoint(signed.get(3), signed.get(4), signed.get(5), units.get(1));
        final DimensionalValue width = new DimensionalValue(
                Double.parseDouble(numerics.get(0).getText()),
                units.get(2).getText());
        final double windDir = Double.parseDouble(numerics.get(1).getText());
        final DimensionalValue windSpeed = new DimensionalValue(
                Double.parseDouble(numerics.get(2).getText()),
                units.get(3).getText());
        return new SegmentModel(
                "segment",
                from,
                to,
                Optional.of(width),
                Optional.of(windDir),
                Optional.of(windSpeed));
    }

    private static String airport(final CoreFlightDSLParser.AirportCodeContext ctx) {
        return ctx.AIRPORT_CODE().getText();
    }

    private static Waypoint waypoint(final CoreFlightDSLParser.SignedNumberContext lat,
                                     final CoreFlightDSLParser.SignedNumberContext lon,
                                     final CoreFlightDSLParser.SignedNumberContext alt,
                                     final CoreFlightDSLParser.SegmentUnitContext unit) {
        return new Waypoint(
                signed(lat),
                signed(lon),
                new DimensionalValue(signed(alt), unit.getText()));
    }

    private static double signed(final CoreFlightDSLParser.SignedNumberContext sn) {
        final double v = Double.parseDouble(sn.n.getText());
        return sn.MINUS() != null ? -v : v;
    }

    private static String dateTimeText(final CoreFlightDSLParser.DateTimeContext ctx) {
        if (ctx.STRING() != null) {
            return unquote(ctx.STRING().getText());
        }
        return ctx.DATETIME().getText();
    }

    private static String unquote(final String raw) {
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }
}
