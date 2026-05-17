import gen.CoreFlightDSLLexer;
import gen.CoreFlightDSLParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * Minimal ANTLR demo: parse tree only (full validation uses {@link pt.isep.sem4pi.coreflightdsl.FlightPlanImportService}).
 */
public final class Main {

    private Main() {
    }

    public static void main(final String[] args) throws Exception {
        final CharStream input = args.length >= 1
                ? CharStreams.fromFileName(args[0])
                : CharStreams.fromString(sampleFlightPlan(), "<stdin>");

        final CoreFlightDSLLexer lexer = new CoreFlightDSLLexer(input);
        final CommonTokenStream tokens = new CommonTokenStream(lexer);
        final CoreFlightDSLParser parser = new CoreFlightDSLParser(tokens);
        final ParseTree tree = parser.flightPlan();
        System.out.println(tree.toStringTree(parser));
    }

    private static String sampleFlightPlan() {
        return """
                flight DEMO01 regular {
                  leg {
                    departure OPO
                    arrival MAD
                    route { from OPO to MAD }
                    segment {
                      from 41.2 -8.6 100 FT
                      to 40.5 -3.5 1000 FT
                      width 5 NM wind 270 15 KT
                    }
                    fuel { 4200 kg }
                  }
                }
                """;
    }
}
