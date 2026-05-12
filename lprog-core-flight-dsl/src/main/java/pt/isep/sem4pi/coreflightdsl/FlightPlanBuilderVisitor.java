package pt.isep.sem4pi.coreflightdsl;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;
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
 * Visitor pass (§3.4.4.3–4): builds domain objects from the parse tree.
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
        return new FlightPlanModel(id, kind, legs);
    }

    @Override
    public LegModel visitLeg(final CoreFlightDSLParser.LegContext ctx) {
        final String dep = airport(ctx.dep);
        final String arr = airport(ctx.arr);
        final RouteModel route = new RouteModel(airport(ctx.origin), airport(ctx.destination));
        final List<SegmentModel> segments = new ArrayList<>();
        for (final CoreFlightDSLParser.SegmentContext s : ctx.segment()) {
            segments.add(visitSegment(s));
        }
        final DimensionalValue fuelQty = new DimensionalValue(
                Double.parseDouble(ctx.fuelQty.getText()),
                ctx.fuelUnit.getText());
        final Optional<String> depTime = ctx.depTime == null
                ? Optional.empty()
                : Optional.of(unquote(ctx.depTime.getText()));
        return new LegModel(dep, arr, route, segments, new FuelModel(fuelQty), depTime);
    }

    @Override
    public SegmentModel visitSegment(final CoreFlightDSLParser.SegmentContext ctx) {
        // Order in tree: 6× signedNumber (from/to lat,lon,alt), 4× IDENTIFIER (alt units, w unit, wind unit),
        // 3× NUMERIC (width, wind dir, wind speed)
        final List<CoreFlightDSLParser.SignedNumberContext> sns = ctx.signedNumber();
        final List<TerminalNode> ids = ctx.IDENTIFIER();
        final List<TerminalNode> nums = ctx.NUMERIC();

        final Waypoint from = waypoint(
                sns.get(0), sns.get(1), sns.get(2), ids.get(0).getSymbol());
        final Waypoint to = waypoint(
                sns.get(3), sns.get(4), sns.get(5), ids.get(1).getSymbol());

        final DimensionalValue width = new DimensionalValue(
                Double.parseDouble(nums.get(0).getText()),
                ids.get(2).getText());
        final double windDir = Double.parseDouble(nums.get(1).getText());
        final DimensionalValue windSpd = new DimensionalValue(
                Double.parseDouble(nums.get(2).getText()),
                ids.get(3).getText());
        return new SegmentModel(from, to, width, windDir, windSpd);
    }

    private static String airport(final CoreFlightDSLParser.AirportCodeContext ctx) {
        return ctx.IDENTIFIER().getText();
    }

    private static Waypoint waypoint(final CoreFlightDSLParser.SignedNumberContext lat,
                                     final CoreFlightDSLParser.SignedNumberContext lon,
                                     final CoreFlightDSLParser.SignedNumberContext alt,
                                     final Token altUnit) {
        return new Waypoint(
                signed(lat),
                signed(lon),
                new DimensionalValue(signed(alt), altUnit.getText()));
    }

    private static double signed(final CoreFlightDSLParser.SignedNumberContext sn) {
        final double v = Double.parseDouble(sn.n.getText());
        return sn.MINUS() != null ? -v : v;
    }

    private static String unquote(final String raw) {
        if (raw.length() >= 2 && raw.startsWith("\"") && raw.endsWith("\"")) {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }
}
