import gen.CoreFlightDSLLexer;
import gen.CoreFlightDSLParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

/**
 * Minimal ANTLR pipeline (same pattern as the course Hello example): CharStream → Lexer →
 * CommonTokenStream → Parser → start rule → print parse tree with {@code toStringTree(parser)}.
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) throws Exception {
        CharStream input;
        if (args.length >= 1) {
            input = CharStreams.fromFileName(args[0]);
        } else {
            input = CharStreams.fromString(sampleFlightPlan(), "<stdin>");
        }

        CoreFlightDSLLexer lexer = new CoreFlightDSLLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CoreFlightDSLParser parser = new CoreFlightDSLParser(tokens);
        ParseTree tree = parser.flightPlan();
        System.out.println(tree.toStringTree(parser));
    }

    /** Used when no file argument is passed (mirrors a tiny inline Hello-style input). */
    private static String sampleFlightPlan() {
        return """
                PLAN {
                  ID 1
                  TYPE REGULAR
                  ROUTE "DEMO01"
                  DEPARTURE_TIME "10:00"
                  LEG {
                    DEPARTURE LIS
                    ARRIVAL OPO
                    FUEL { QUANTITY 1000 UNIT kg }
                    FLIGHT_PROFILE {
                      CLIMB {
                        { ALTITUDE { VALUE 0 UNIT m } SPEED { VALUE 210 UNIT KNOTS } RATE_CLIMB { VALUE 5 UNIT m/s } }
                      }
                      DESCEND {
                        { ALTITUDE { VALUE 1000 UNIT m } SPEED { VALUE 180 UNIT KNOTS } RATE_DESCENT { VALUE -3 UNIT m/s } }
                      }
                      CRUISE { SPEED { VALUE 420 UNIT KNOTS } }
                    }
                    SEGMENTS {
                      {
                        MODE cruise
                        START { LATITUDE 38.7 LONGITUDE -9.1 ALTITUDE { QUANTITY 1000 UNIT m } }
                        END { LATITUDE 41.2 LONGITUDE -8.6 ALTITUDE { QUANTITY 1000 UNIT m } }
                      }
                    }
                  }
                }
                """;
    }
}
