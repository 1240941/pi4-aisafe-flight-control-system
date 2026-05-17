package pt.isep.sem4pi.coreflightdsl;

import gen.CoreFlightDSLBaseListener;
import gen.CoreFlightDSLParser;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.List;

/**
 * Listener: counts {@code segment} nodes per {@code leg} for cross-check with the visitor.
 */
public final class SegmentStructureListener extends CoreFlightDSLBaseListener {

    private final List<Integer> segmentsPerLeg = new ArrayList<>();
    private int segmentsInCurrentLeg;

    @Override
    public void enterLeg(final CoreFlightDSLParser.LegContext ctx) {
        segmentsInCurrentLeg = 0;
    }

    @Override
    public void exitLeg(final CoreFlightDSLParser.LegContext ctx) {
        segmentsPerLeg.add(segmentsInCurrentLeg);
    }

    @Override
    public void enterSegment(final CoreFlightDSLParser.SegmentContext ctx) {
        segmentsInCurrentLeg++;
    }

    public static List<Integer> countSegmentsPerLeg(final CoreFlightDSLParser.FlightPlanContext tree) {
        final SegmentStructureListener listener = new SegmentStructureListener();
        ParseTreeWalker.DEFAULT.walk(listener, tree);
        return listener.segmentsPerLeg;
    }
}
