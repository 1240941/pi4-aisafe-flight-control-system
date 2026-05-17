package pt.isep.sem4pi.coreflightdsl;

import gen.FlightDSLBaseListener;
import gen.FlightDSLParser;
import org.antlr.v4.runtime.tree.ParseTreeWalker;

import java.util.ArrayList;
import java.util.List;

/**
 * US083 listener: counts {@code segment} nodes per {@code leg}.
 */
public final class FlightDSLSegmentStructureListener extends FlightDSLBaseListener {

    private final List<Integer> segmentsPerLeg = new ArrayList<>();
    private int segmentsInCurrentLeg;

    @Override
    public void enterLeg(final FlightDSLParser.LegContext ctx) {
        segmentsInCurrentLeg = 0;
    }

    @Override
    public void exitLeg(final FlightDSLParser.LegContext ctx) {
        segmentsPerLeg.add(segmentsInCurrentLeg);
    }

    @Override
    public void enterSegment(final FlightDSLParser.SegmentContext ctx) {
        segmentsInCurrentLeg++;
    }

    public static List<Integer> countSegmentsPerLeg(final FlightDSLParser.FlightPlanContext tree) {
        final FlightDSLSegmentStructureListener listener = new FlightDSLSegmentStructureListener();
        ParseTreeWalker.DEFAULT.walk(listener, tree);
        return listener.segmentsPerLeg;
    }
}
