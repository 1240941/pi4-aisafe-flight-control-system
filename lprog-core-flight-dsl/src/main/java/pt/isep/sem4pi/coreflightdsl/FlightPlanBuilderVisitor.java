package pt.isep.sem4pi.coreflightdsl;

import gen.CoreFlightDSLBaseVisitor;
import gen.CoreFlightDSLParser;
import pt.isep.sem4pi.coreflightdsl.domain.DimensionalValue;
import pt.isep.sem4pi.coreflightdsl.domain.FlightKind;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.FuelModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.ProfileRow;
import pt.isep.sem4pi.coreflightdsl.domain.RouteModel;
import pt.isep.sem4pi.coreflightdsl.domain.SegmentModel;
import pt.isep.sem4pi.coreflightdsl.domain.Waypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Visitor pass: builds domain objects from the JSON-aligned parse tree.
 */
public final class FlightPlanBuilderVisitor extends CoreFlightDSLBaseVisitor<Object> {

    @Override
    public FlightPlanModel visitFlightPlan(final CoreFlightDSLParser.FlightPlanContext ctx) {
        final String id = ctx.id.getText();
        final FlightKind kind = ctx.flightType().REGULAR() != null ? FlightKind.REGULAR : FlightKind.CHARTER;
        final Optional<String> route = Optional.of(unquote(ctx.route.getText())).filter(s -> !s.isBlank());
        final Optional<String> depTime = Optional.of(unquote(ctx.depTime.getText())).filter(s -> !s.isBlank());
        final List<LegModel> legs = new ArrayList<>();
        for (final CoreFlightDSLParser.LegContext leg : ctx.leg()) {
            legs.add(visitLeg(leg));
        }
        return new FlightPlanModel(id, kind, route, depTime, legs);
    }

    @Override
    public LegModel visitLeg(final CoreFlightDSLParser.LegContext ctx) {
        final String dep = ctx.dep.getText();
        final String arr = ctx.arr.getText();
        final RouteModel route = new RouteModel(dep, arr);
        final CoreFlightDSLParser.FlightProfileContext fp = ctx.flightProfile();
        final List<ProfileRow> climb = new ArrayList<>();
        for (final CoreFlightDSLParser.ClimbRowContext row : fp.climbRow()) {
            climb.add(visitClimbRow(row));
        }
        final List<ProfileRow> descend = new ArrayList<>();
        for (final CoreFlightDSLParser.DescendRowContext row : fp.descendRow()) {
            descend.add(visitDescendRow(row));
        }
        final Optional<DimensionalValue> cruise = Optional.of(dimFromValue(fp.cruiseSpeedDim().dimValue()));
        final List<SegmentModel> segments = new ArrayList<>();
        for (final CoreFlightDSLParser.SegmentEntryContext s : ctx.segmentEntry()) {
            segments.add(visitSegmentEntry(s));
        }
        final DimensionalValue fuelQty = new DimensionalValue(
                Double.parseDouble(ctx.fuelQty.getText()),
                ctx.fuelUnit.getText());
        return new LegModel(dep, arr, route, climb, descend, cruise, segments, new FuelModel(fuelQty));
    }

    @Override
    public ProfileRow visitClimbRow(final CoreFlightDSLParser.ClimbRowContext ctx) {
        return new ProfileRow(
                dimFromBlock(ctx.altDim),
                dimFromBlock(ctx.spdDim),
                dimFromBlock(ctx.rateDim));
    }

    @Override
    public ProfileRow visitDescendRow(final CoreFlightDSLParser.DescendRowContext ctx) {
        return new ProfileRow(
                dimFromBlock(ctx.altDim),
                dimFromBlock(ctx.spdDim),
                dimFromBlock(ctx.rateDim));
    }

    private static DimensionalValue dimFromBlock(final CoreFlightDSLParser.DimBlockContext ctx) {
        return dimFromValue(ctx.dimValue());
    }

    private static DimensionalValue dimFromValue(final CoreFlightDSLParser.DimValueContext ctx) {
        return new DimensionalValue(
                Double.parseDouble(ctx.v.getText()),
                ctx.u.getText());
    }

    @Override
    public SegmentModel visitSegmentEntry(final CoreFlightDSLParser.SegmentEntryContext ctx) {
        final String mode = ctx.segmentMode.getText();
        final Waypoint from = waypointFrom(ctx.startWp);
        final Waypoint to = waypointFrom(ctx.endWp);
        return new SegmentModel(mode, from, to);
    }

    private static Waypoint waypointFrom(final CoreFlightDSLParser.WaypointBlockContext ctx) {
        return new Waypoint(
                signed(ctx.lat),
                signed(ctx.lon),
                new DimensionalValue(
                        Double.parseDouble(ctx.altQty.getText()),
                        ctx.altUnit.getText()));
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
