package pt.isep.sem4pi.coreflightdsl;

import gen.FlightDSLBaseVisitor;
import gen.FlightDSLParser;
import pt.isep.sem4pi.coreflightdsl.domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * US083 visitor: builds {@link FlightPlanModel} from the block-oriented FlightDSL parse tree.
 */
public final class FlightDSLBuilderVisitor extends FlightDSLBaseVisitor<Object> {

    @Override
    public FlightPlanModel visitFlightPlan(final FlightDSLParser.FlightPlanContext ctx) {
        final String id = ctx.flightId.getText();
        final FlightKind kind = ctx.flightType().REGULAR() != null ? FlightKind.REGULAR : FlightKind.CHARTER;
        final List<LegModel> legs = new ArrayList<>();
        for (final FlightDSLParser.LegContext leg : ctx.leg()) {
            legs.add(visitLeg(leg));
        }
        final Optional<String> depTime = firstLegDepartureTime(ctx);
        final Optional<String> routeDesignator = legs.isEmpty()
                ? Optional.empty()
                : Optional.of(legs.getFirst().route().originAirport() + "-"
                        + legs.getFirst().route().destinationAirport());
        return new FlightPlanModel(id, kind, routeDesignator, depTime, legs);
    }

    private static Optional<String> firstLegDepartureTime(final FlightDSLParser.FlightPlanContext ctx) {
        for (final FlightDSLParser.LegContext leg : ctx.leg()) {
            if (leg.depTime != null) {
                return Optional.of(dateTimeText(leg.depTime));
            }
        }
        return Optional.empty();
    }

    @Override
    public LegModel visitLeg(final FlightDSLParser.LegContext ctx) {
        final List<SegmentModel> segments = new ArrayList<>();
        for (final FlightDSLParser.SegmentContext segment : ctx.segment()) {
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
    public SegmentModel visitSegment(final FlightDSLParser.SegmentContext ctx) {
        final List<FlightDSLParser.SignedNumberContext> signed = ctx.signedNumber();
        final List<FlightDSLParser.SegmentUnitContext> units = ctx.segmentUnit();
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

    private static String airport(final FlightDSLParser.AirportCodeContext ctx) {
        return ctx.AIRPORT_CODE().getText();
    }

    private static Waypoint waypoint(final FlightDSLParser.SignedNumberContext lat,
                                     final FlightDSLParser.SignedNumberContext lon,
                                     final FlightDSLParser.SignedNumberContext alt,
                                     final FlightDSLParser.SegmentUnitContext unit) {
        return new Waypoint(
                signed(lat),
                signed(lon),
                new DimensionalValue(signed(alt), unit.getText()));
    }

    private static double signed(final FlightDSLParser.SignedNumberContext sn) {
        final double v = Double.parseDouble(sn.n.getText());
        return sn.MINUS() != null ? -v : v;
    }

    private static String dateTimeText(final FlightDSLParser.DateTimeContext ctx) {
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
