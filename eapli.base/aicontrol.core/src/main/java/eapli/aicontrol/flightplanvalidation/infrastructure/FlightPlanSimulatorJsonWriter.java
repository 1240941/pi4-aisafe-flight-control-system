package eapli.aicontrol.flightplanvalidation.infrastructure;

import eapli.aicontrol.flightplanmanagement.domain.FlightPlan;
import eapli.aicontrol.flightplanvalidation.domain.ValidationIssue;
import eapli.aicontrol.flightplanvalidation.ports.PhysicsValidationResult;
import eapli.aicontrol.flightroutemanagement.domain.FlightRoute;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/**
 * Builds a SCOMP-compatible {@code flight_plan.json} from a registered plan and route.
 */
public final class FlightPlanSimulatorJsonWriter {

    /** Max climb altitude in {@link #TEMPLATE_RESOURCE} (metres); used for AC4 service-ceiling gate. */
    public static final int MAX_PROFILE_ALTITUDE_METERS = 12_000;

    private static final String TEMPLATE_RESOURCE = "flightplanvalidation/simulator_plan_template.json";
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private FlightPlanSimulatorJsonWriter() {
    }

    public static Path write(final FlightPlan plan, final FlightRoute route, final Path workDir) throws IOException {
        Files.createDirectories(workDir);
        final String json = loadTemplate()
                .replace("{{ID}}", String.valueOf(simulatorPlanId(plan)))
                .replace("{{ROUTE}}", escapeJson(plan.flightDesignator()))
                .replace("{{DEP_TIME}}", escapeJson(plan.departureDateTime().toLocalTime().format(TIME_FORMAT)))
                .replace("{{FUEL}}", String.valueOf(Math.round(plan.fuelLoad())))
                .replace("{{DEP}}", escapeJson(route.departureIata()))
                .replace("{{ARR}}", escapeJson(route.arrivalIata()));
        final Path out = workDir.resolve("flight_plan.json");
        Files.writeString(out, json, StandardCharsets.UTF_8);
        return out;
    }

    private static int simulatorPlanId(final FlightPlan plan) {
        return Math.floorMod(plan.flightDesignator().hashCode(), 900_000) + 100_000;
    }

    private static String loadTemplate() throws IOException {
        try (InputStream in = FlightPlanSimulatorJsonWriter.class.getClassLoader().getResourceAsStream(TEMPLATE_RESOURCE)) {
            if (in == null) {
                throw new IOException("Missing classpath resource: " + TEMPLATE_RESOURCE);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String escapeJson(final String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
