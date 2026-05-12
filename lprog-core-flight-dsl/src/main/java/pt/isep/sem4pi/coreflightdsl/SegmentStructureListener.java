package pt.isep.sem4pi.coreflightdsl;

import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Listener pass (§3.4.4.3–4): counts segments per leg for cross-check with the visitor-built model.
 */
public final class SegmentStructureListener extends CoreFlightDSLBaseListener {

    private final List<Integer> segmentsPerLeg = new ArrayList<>();
    private int segmentCountInCurrentLeg;

    @Override
    public void enterLeg(final CoreFlightDSLParser.LegContext ctx) {
        segmentCountInCurrentLeg = 0;
    }

    @Override
    public void exitLeg(final CoreFlightDSLParser.LegContext ctx) {
        segmentsPerLeg.add(segmentCountInCurrentLeg);
    }

    @Override
    public void enterSegment(final CoreFlightDSLParser.SegmentContext ctx) {
        segmentCountInCurrentLeg++;
    }

    public List<Integer> segmentsPerLeg() {
        return Collections.unmodifiableList(segmentsPerLeg);
    }

    /** Walk the parse tree with this listener (required listener usage). */
    public static List<Integer> countSegmentsPerLeg(final CoreFlightDSLParser.FlightPlanContext tree) {
        final SegmentStructureListener listener = new SegmentStructureListener();
        ParseTreeWalker.DEFAULT.walk(listener, tree);
        return listener.segmentsPerLeg();
    }
}
