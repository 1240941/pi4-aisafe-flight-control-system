package eapli.aicontrol.flightplanmanagement.domain;

import org.junit.jupiter.api.Test;
import pt.isep.sem4pi.coreflightdsl.domain.DimensionalValue;
import pt.isep.sem4pi.coreflightdsl.domain.FlightKind;
import pt.isep.sem4pi.coreflightdsl.domain.FlightPlanModel;
import pt.isep.sem4pi.coreflightdsl.domain.FuelModel;
import pt.isep.sem4pi.coreflightdsl.domain.LegModel;
import pt.isep.sem4pi.coreflightdsl.domain.RouteModel;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImportedFlightPlanTest {

    @Test
    void fromModelMapsHeaderAndEndpoints() {
        final FlightPlanModel model = new FlightPlanModel(
                "DEMO01",
                FlightKind.REGULAR,
                Optional.of("OPO-MAD"),
                Optional.empty(),
                List.of(new LegModel(
                        "OPO",
                        "MAD",
                        new RouteModel("OPO", "MAD"),
                        List.of(),
                        List.of(),
                        Optional.empty(),
                        List.of(),
                        new FuelModel(new DimensionalValue(4200, "kg")))));

        final ImportedFlightPlan imported = ImportedFlightPlan.fromModel(model, Optional.of("plan.flight"));

        assertEquals("DEMO01", imported.flightId());
        assertEquals("REGULAR", imported.kind());
        assertEquals(1, imported.legCount());
        assertEquals("OPO", imported.firstDepartureAirport());
        assertEquals("MAD", imported.lastArrivalAirport());
        assertEquals("plan.flight", imported.sourcePath().orElseThrow());
    }

    @Test
    void rejectBlankFlightId() {
        assertThrows(IllegalArgumentException.class, () -> new ImportedFlightPlan(
                " ",
                "REGULAR",
                1,
                "OPO",
                "MAD",
                Optional.empty()));
    }
}
